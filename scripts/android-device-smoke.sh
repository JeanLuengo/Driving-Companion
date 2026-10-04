#!/usr/bin/env bash
set -euo pipefail

dc_script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
dc_project_root="$(cd "$dc_script_dir/.." && pwd)"
dc_apk="$dc_project_root/android-app/app/build/outputs/apk/real/debug/app-real-debug.apk"
dc_package='com.example.drivingcompanion'
dc_adb="$(command -v adb || true)"
dc_serial=''
dc_skip_install=false

usage() {
  printf 'Uso: %s [--serial SERIAL] [--skip-install]\n' "${0##*/}" >&2
}

while (($#)); do
  case "$1" in
    --serial)
      if (($# < 2)) || [[ -z "$2" ]] || [[ -n "$dc_serial" ]]; then
        usage
        exit 2
      fi
      dc_serial="$2"
      shift 2
      ;;
    --skip-install)
      dc_skip_install=true
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      usage
      exit 2
      ;;
  esac
done

if [[ -z "$dc_adb" && -x /opt/homebrew/share/android-commandlinetools/platform-tools/adb ]]; then
  dc_adb=/opt/homebrew/share/android-commandlinetools/platform-tools/adb
fi
if [[ -z "$dc_adb" || ! -x "$dc_adb" ]]; then
  printf 'Erro: adb não encontrado no PATH nem no caminho alternativo do Homebrew.\n' >&2
  exit 1
fi

if [[ ! -f "$dc_apk" || ! -s "$dc_apk" ]]; then
  printf 'Erro: APK realDebug ausente ou vazio: %s\n' "$dc_apk" >&2
  exit 1
fi

dc_devices="$($dc_adb devices)"
dc_authorized=()
dc_unauthorized=()
while IFS=$'\t' read -r dc_id dc_state; do
  [[ -n "$dc_id" && "$dc_id" != 'List of devices attached' ]] || continue
  case "$dc_state" in
    device) dc_authorized+=("$dc_id") ;;
    unauthorized) dc_unauthorized+=("$dc_id") ;;
  esac
done <<< "$dc_devices"

if [[ -n "$dc_serial" ]]; then
  for dc_id in "${dc_unauthorized[@]}"; do
    if [[ "$dc_id" == "$dc_serial" ]]; then
      printf 'Erro: o device selecionado não está autorizado. Confirme o diálogo de depuração USB e tente novamente.\n' >&2
      exit 1
    fi
  done
  dc_selected=false
  for dc_id in "${dc_authorized[@]}"; do
    if [[ "$dc_id" == "$dc_serial" ]]; then dc_selected=true; break; fi
  done
  if [[ "$dc_selected" != true ]]; then
    printf 'Erro: o serial selecionado não corresponde a um device autorizado conectado.\n' >&2
    exit 1
  fi
else
  if ((${#dc_unauthorized[@]})); then
    printf 'Erro: há device(s) ADB não autorizado(s); autorize a depuração USB no aparelho.\n' >&2
    exit 1
  fi
  if ((${#dc_authorized[@]} == 0)); then
    printf 'Erro: nenhum device ADB autorizado conectado. Conecte o POCO e autorize a depuração USB.\n' >&2
    exit 1
  fi
  if ((${#dc_authorized[@]} != 1)); then
    printf 'Erro: encontrados %s devices autorizados; selecione um com --serial SERIAL.\n' "${#dc_authorized[@]}" >&2
    exit 1
  fi
  dc_serial="${dc_authorized[0]}"
fi

dc_adb_device=("$dc_adb" -s "$dc_serial")
dc_model="$("${dc_adb_device[@]}" shell getprop ro.product.model | tr -d '\r')"
dc_api="$("${dc_adb_device[@]}" shell getprop ro.build.version.sdk | tr -d '\r')"
printf 'Device: %s | Android API: %s\n' "${dc_model:-desconhecido}" "${dc_api:-desconhecida}"

if [[ "$dc_skip_install" == true ]]; then
  dc_package_list="$("${dc_adb_device[@]}" shell pm list packages "$dc_package" | tr -d '\r')"
  if [[ "$dc_package_list" != "package:$dc_package" ]]; then
    printf 'Erro: pacote %s não está instalado; conclua a instalação manual antes de --skip-install.\n' "$dc_package" >&2
    exit 1
  fi
  printf 'Instalação: pacote existente no aparelho (--skip-install).\n'
else
  "${dc_adb_device[@]}" install -r "$dc_apk"
fi
"${dc_adb_device[@]}" shell am force-stop "$dc_package"
"${dc_adb_device[@]}" shell monkey -p "$dc_package" -c android.intent.category.LAUNCHER 1 >/dev/null
sleep 2
if "${dc_adb_device[@]}" shell pidof "$dc_package" >/dev/null 2>&1; then
  printf 'Launch: OK (processo ativo)\n'
else
  printf 'Launch: FALHOU (processo não encontrado)\n' >&2
  exit 1
fi
