#!/usr/bin/env bash
set -euo pipefail

dc_package='com.example.drivingcompanion'
dc_adb="$(command -v adb || true)"
dc_serial="${ANDROID_SERIAL:-}"
dc_tmpdir=''
dc_remote_xml="/data/local/tmp/drivingcompanion-app-control-$$-${RANDOM}.xml"

usage() {
  printf 'Uso: %s status | navigate <Home|Música|Navegação|Performance|Mais|Configurações|Diagnóstico|Saúde|Economia> | click <Conectar simulador OBD|Desconectar simulador|Executar consulta|Horizontal|Vertical|Layout: Central|Layout: 5 círculos>\n' "${0##*/}" >&2
}
fail() { printf 'Erro: %s\n' "$1" >&2; exit 1; }

if [[ -z "$dc_adb" && -x /opt/homebrew/share/android-commandlinetools/platform-tools/adb ]]; then
  dc_adb=/opt/homebrew/share/android-commandlinetools/platform-tools/adb
fi
[[ -n "$dc_adb" && -x "$dc_adb" ]] || fail 'adb não encontrado no PATH nem no caminho alternativo do Homebrew.'
command -v xmllint >/dev/null 2>&1 || fail 'xmllint é necessário para validar a árvore de acessibilidade.'

if (($# == 1)) && [[ "$1" == status ]]; then
  dc_command=status
  dc_target=''
elif (($# == 2)); then
  dc_command="$1"; dc_target="$2"
  case "$dc_command:$dc_target" in
    navigate:Home|navigate:Música|navigate:Navegação|navigate:Performance|navigate:Mais|navigate:Configurações|navigate:Diagnóstico|navigate:Saúde|navigate:Economia|click:Conectar\ simulador\ OBD|click:Desconectar\ simulador|click:Executar\ consulta|click:Horizontal|click:Vertical|click:Layout:\ Central|click:Layout:\ 5\ círculos) ;;
    *) usage; exit 2 ;;
  esac
else
  usage; exit 2
fi

dc_devices="$("$dc_adb" devices 2>/dev/null)" || fail 'não foi possível listar dispositivos ADB.'
dc_authorized=(); dc_unauthorized=()
while IFS=$'\t' read -r dc_id dc_state; do
  [[ -n "$dc_id" && "$dc_id" != 'List of devices attached' ]] || continue
  case "$dc_state" in device) dc_authorized+=("$dc_id") ;; unauthorized) dc_unauthorized+=("$dc_id") ;; esac
done <<< "$dc_devices"
if [[ -n "$dc_serial" ]]; then
  dc_found=false
  for dc_id in "${dc_authorized[@]}"; do [[ "$dc_id" == "$dc_serial" ]] && dc_found=true; done
  [[ "$dc_found" == true ]] || fail 'ANDROID_SERIAL não corresponde a um dispositivo autorizado conectado.'
else
  ((${#dc_authorized[@]} == 1)) || fail "esperado exatamente um dispositivo ADB autorizado; encontrados ${#dc_authorized[@]}. Defina ANDROID_SERIAL se houver vários."
  ((${#dc_unauthorized[@]} == 0)) || fail 'há dispositivo(s) ADB não autorizado(s); nenhum diálogo de autorização será acionado por este script.'
  dc_serial="${dc_authorized[0]}"
fi
dc_device=("$dc_adb" -s "$dc_serial")

dc_tmpdir="$(mktemp -d "${TMPDIR:-/tmp}/drivingcompanion-app-control.XXXXXX")" || fail 'não foi possível criar diretório temporário próprio.'
dc_cleanup() {
  if [[ -n "$dc_tmpdir" && -d "$dc_tmpdir" ]]; then rm -rf -- "$dc_tmpdir"; fi
  if ((${#dc_device[@]})); then "${dc_device[@]}" shell rm -f "$dc_remote_xml" >/dev/null 2>&1 || true; fi
}
trap dc_cleanup EXIT HUP INT TERM

dc_require_foreground() {
  local dc_state dc_window
  dc_state="$("${dc_device[@]}" shell dumpsys activity activities 2>/dev/null | awk -v pkg="$dc_package" '
    /topResumedActivity=|mResumedActivity:/ {
      for (i=1; i<=NF; i++) {
        component=$i
        sub(/^[^=]*=/, "", component)
        separator=index(component, "/")
        if (separator > 1 && substr(component, 1, separator-1) == pkg) { print "foreground"; exit }
      }
    }
  ')" || true
  [[ "$dc_state" == foreground ]] || fail 'Driving Companion não está exatamente em primeiro plano.'
  dc_window="$("${dc_device[@]}" shell dumpsys window 2>/dev/null | awk -v pkg="$dc_package" '
    /mCurrentFocus=/ {
      for (i=1; i<=NF; i++) {
        component=$i
        separator=index(component, "/")
        if (separator > 1 && substr(component, 1, separator-1) == pkg) { print "focused"; exit }
      }
    }
  ')" || true
  [[ "$dc_window" == focused ]] || fail 'A janela focada não é do Driving Companion; nenhum evento será enviado a um overlay ou outro app.'
}
dc_dump_ui() {
  local dc_xml
  "${dc_device[@]}" shell uiautomator dump "$dc_remote_xml" >/dev/null 2>&1 || fail 'falha ao obter a árvore UIAutomator.'
  dc_xml="$("${dc_device[@]}" exec-out cat "$dc_remote_xml" 2>/dev/null | tr -d '\r')" || fail 'falha ao ler a árvore UIAutomator.'
  [[ -n "$dc_xml" ]] && printf '%s' "$dc_xml" | xmllint --noout - 2>/dev/null || fail 'árvore UIAutomator vazia ou inválida.'
  printf '%s' "$dc_xml"
}
dc_xpath() {
  local dc_xml="$1" dc_expr="$2"
  printf '%s' "$dc_xml" | xmllint --xpath "$dc_expr" - 2>/dev/null
}
dc_texts() {
  local dc_xml="$1"
  dc_xpath "$dc_xml" "//node[@package='$dc_package'][normalize-space(@text)!=\"\"]/@text | //node[@package='$dc_package'][normalize-space(@content-desc)!=\"\"]/@content-desc" \
    | sed -E 's/^ text="([^"]*)"$/\1/; s/^ content-desc="([^"]*)"$/\1/'
}
dc_get_target_bounds() {
  local dc_xml="$1" dc_label="$2" dc_bounds dc_count dc_xpath_label
  dc_xpath_label="$dc_label"
  [[ "$dc_label" == Configurações && "$dc_command" == navigate ]] && dc_xpath_label='Config.'
  dc_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and (@text='$dc_xpath_label' or @content-desc='$dc_xpath_label')])")" || fail 'falha ao consultar o rótulo na árvore UIAutomator.'
  [[ "$dc_count" == 1 ]] || fail "rótulo exato \"$dc_label\" ausente ou ambíguo na tela."
  dc_bounds="$(dc_xpath "$dc_xml" "string((//node[@package='$dc_package' and (@text='$dc_xpath_label' or @content-desc='$dc_xpath_label')]/ancestor-or-self::node[@package='$dc_package' and @clickable='true' and @focusable='true' and @enabled='true'])[last()]/@bounds)")" || true
  [[ "$dc_bounds" =~ ^\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]$ ]] || return 1
  printf '%s' "$dc_bounds"
}
dc_target_selected() {
  local dc_xml="$1" dc_label="$2" dc_xpath_label="$2" dc_count
  [[ "$dc_label" == Configurações && "$dc_command" == navigate ]] && dc_xpath_label='Config.'
  dc_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and (@text='$dc_xpath_label' or @content-desc='$dc_xpath_label')]/ancestor-or-self::node[@package='$dc_package' and @focusable='true' and @selected='true'])")" || fail 'falha ao consultar seleção do destino.'
  [[ "$dc_count" == 1 ]] || return 1
  # Secondary screens also highlight Mais. Only the actual hub is already at this destination.
  if [[ "$dc_label" == Mais && "$dc_command" == navigate ]]; then
    [[ "$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='MAIS'])")" == 1 ]] || return 1
  fi
}
dc_focused_bounds() {
  local dc_xml="$1" dc_count
  dc_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @focused='true'])")" || fail 'falha ao verificar foco de teclado.'
  [[ "$dc_count" == 1 ]] || { printf ''; return 0; }
  dc_xpath "$dc_xml" "string(//node[@package='$dc_package' and @focused='true']/@bounds)"
}

dc_require_foreground
dc_xml="$(dc_dump_ui)"
if [[ "$dc_command" == status ]]; then
  printf 'Dispositivo: %s\n' "$dc_serial"
  printf 'App em primeiro plano: %s\n' "$dc_package"
  printf 'Textos visíveis relevantes:\n'
  dc_texts "$dc_xml" | awk 'NF && !seen[$0]++' | sed -n '1,80p'
  dc_rotation="$(dc_xpath "$dc_xml" 'string(/hierarchy/@rotation)')" || fail 'falha ao ler orientação da hierarquia.'
  case "$dc_rotation" in
    0|2) printf 'Orientação: retrato (rotation=%s)\n' "$dc_rotation" ;;
    1|3) printf 'Orientação: paisagem (rotation=%s)\n' "$dc_rotation" ;;
    *) printf 'Orientação: não identificada (rotation=%s)\n' "${dc_rotation:-ausente}" ;;
  esac
  exit 0
fi

# Selected Material tabs can expose no click action. BackHandler is the explicit secondary -> hub route.
if [[ "$dc_command" == navigate && "$dc_target" == Mais ]]; then
  dc_more_selected="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='Mais']/ancestor-or-self::node[@focusable='true' and @selected='true'])")"
  dc_hub_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='MAIS'])")"
  if [[ "$dc_more_selected" == 1 && "$dc_hub_count" == 0 ]]; then
    dc_secondary_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and (@text='Configurações' or @text='Scanner OBD-II' or @text='SAÚDE' or @text='ECONOMIA') and not(ancestor-or-self::node[@clickable='true'])])")"
    [[ "$dc_secondary_count" == 1 ]] || fail 'não foi possível confirmar uma tela secundária conhecida; Back não foi enviado.'
    dc_require_foreground
    "${dc_device[@]}" shell input keyevent KEYCODE_BACK >/dev/null 2>&1 || fail 'falha ao voltar ao hub Mais.'
    dc_xml="$(dc_dump_ui)"
    dc_require_foreground
    dc_target_selected "$dc_xml" Mais || fail 'Back foi enviado, mas o hub Mais não foi confirmado.'
    printf 'Ação enviada: navigate Mais (voltar da tela secundária)\nDestino selecionado confirmado: Mais\n'
    exit 0
  fi
fi

if [[ "$dc_command" == navigate ]] && dc_target_selected "$dc_xml" "$dc_target"; then
  printf 'Destino "%s" já está selecionado; nenhuma ação necessária.\n' "$dc_target"
  exit 0
fi
dc_bounds="$(dc_get_target_bounds "$dc_xml" "$dc_target")" || fail "rótulo \"$dc_target\" não possui um nó clicável e focusable único com bounds válidos."

dc_focus_ok=false
for ((dc_step=0; dc_step<=32; dc_step++)); do
  dc_focus="$(dc_focused_bounds "$dc_xml")"
  if [[ "$dc_focus" == "$dc_bounds" ]]; then dc_focus_ok=true; break; fi
  ((dc_step < 32)) || break
  dc_require_foreground
  "${dc_device[@]}" shell input keyevent KEYCODE_TAB >/dev/null 2>&1 || fail 'falha ao avançar foco com Tab.'
  dc_xml="$(dc_dump_ui)"
  dc_require_foreground
  dc_current_bounds="$(dc_get_target_bounds "$dc_xml" "$dc_target")" || fail 'a tela ou os bounds do alvo mudaram durante navegação por Tab.'
  [[ "$dc_current_bounds" == "$dc_bounds" ]] || fail 'os bounds do alvo mudaram durante navegação por Tab.'
done
[[ "$dc_focus_ok" == true ]] || fail "alvo \"$dc_target\" não recebeu foco após no máximo 32 Tabs; nenhuma ação foi ativada."

# Dump final comprova alvo, bounds e foco; a checagem de foreground vem imediatamente antes de Enter.
dc_xml="$(dc_dump_ui)"
dc_current_bounds="$(dc_get_target_bounds "$dc_xml" "$dc_target")" || fail 'alvo não está mais disponível antes de Enter.'
dc_focus="$(dc_focused_bounds "$dc_xml")"
[[ "$dc_current_bounds" == "$dc_bounds" && "$dc_focus" == "$dc_bounds" ]] || fail 'foco/bounds não correspondem ao alvo verificado; Enter não foi enviado.'
dc_require_foreground
"${dc_device[@]}" shell input keyevent KEYCODE_ENTER >/dev/null 2>&1 || fail "falha ao enviar Enter para \"$dc_target\"."
dc_xml="$(dc_dump_ui)"
dc_text_output="$(dc_texts "$dc_xml" | awk 'NF && !seen[$0]++' | sed -n '1,80p')"
if [[ "$dc_command" == navigate ]]; then
  if [[ "$dc_target" == Configurações ]]; then
    dc_expected_selected='Mais'
    dc_expected_heading_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='Configurações'])")" || fail 'falha ao verificar heading de Configurações após navegação.'
    [[ "$dc_expected_heading_count" -ge 1 ]] || fail 'Enter foi enviado, mas o heading Configurações não está visível.'
  elif [[ "$dc_target" == Diagnóstico ]]; then
    dc_expected_selected='Mais'
    dc_expected_heading_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='Scanner OBD-II'])")" || fail 'falha ao verificar heading do scanner após navegação.'
    [[ "$dc_expected_heading_count" -eq 1 ]] || fail 'Enter foi enviado, mas o heading Scanner OBD-II não está visível.'
  elif [[ "$dc_target" == Saúde || "$dc_target" == Economia ]]; then
    dc_expected_selected='Mais'
    dc_heading='SAÚDE'
    [[ "$dc_target" == Economia ]] && dc_heading='ECONOMIA'
    dc_expected_heading_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and @text='$dc_heading'])")" || fail 'falha ao verificar heading secundário.'
    [[ "$dc_expected_heading_count" -eq 1 ]] || fail "Enter foi enviado, mas o heading $dc_heading não está visível."
  else
    dc_expected_selected="$dc_target"
  fi
  dc_selected_count="$(dc_xpath "$dc_xml" "count(//node[@package='$dc_package' and (@text='$dc_expected_selected' or @content-desc='$dc_expected_selected')]/ancestor-or-self::node[@package='$dc_package' and @focusable='true' and @selected='true'])")" || fail 'falha ao validar destino selecionado após Enter.'
  [[ "$dc_selected_count" == 1 ]] || fail "Enter foi enviado, mas o destino esperado \"$dc_expected_selected\" não aparece selecionado."
  printf 'Ação enviada: navigate %s\nDestino selecionado confirmado: %s\n' "$dc_target" "$dc_expected_selected"
else
  printf 'Ação enviada: click %s\nTextos atuais:\n%s\n' "$dc_target" "$dc_text_output"
fi
