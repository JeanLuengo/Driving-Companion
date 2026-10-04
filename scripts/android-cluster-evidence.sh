#!/usr/bin/env bash
set -euo pipefail

# Read-only phone inspection. Generated PNG/XML evidence is kept locally, no audio is captured.
dc_tag="${1:-}"
[[ $# == 1 && "$dc_tag" =~ ^[a-z0-9-]+$ ]] || { printf 'Uso: bash %s <tag-minuscula>\n' "${0##*/}" >&2; exit 2; }
dc_adb='/opt/homebrew/share/android-commandlinetools/platform-tools/adb'
dc_package='com.example.drivingcompanion'
dc_serial="${ANDROID_SERIAL:-}"
if [[ -z "$dc_serial" ]]; then
  dc_serial="$("$dc_adb" devices | awk '$2 == "device" {print $1}')"
  [[ -n "$dc_serial" && "$dc_serial" != *$'\n'* ]] || { printf 'Selecione um único dispositivo autorizado.\n' >&2; exit 1; }
fi
dc_device=("$dc_adb" -s "$dc_serial")
dc_project="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
dc_output="$dc_project/evidence/$(date +%F)"
dc_png="$dc_output/$dc_tag.png"
dc_xml="$dc_output/$dc_tag.xml"
dc_remote="/data/local/tmp/drivingcompanion-cluster-$$-${RANDOM}.xml"
[[ ! -e "$dc_png" && ! -e "$dc_xml" ]] || { printf 'A tag já existe; não sobrescrever evidência anterior.\n' >&2; exit 1; }
trap '"${dc_device[@]}" shell rm -f "$dc_remote" >/dev/null 2>&1 || true' EXIT

dc_focus="$("${dc_device[@]}" shell dumpsys window | awk -v pkg="$dc_package" '/mCurrentFocus=/ {
  for(i=1;i<=NF;i++) { slash=index($i,"/"); if(slash>1 && substr($i,1,slash-1)==pkg) {print "app"; exit} }
}')"
[[ "$dc_focus" == app ]] || { printf 'A janela focada não pertence ao app.\n' >&2; exit 1; }
mkdir -p "$dc_output"
"${dc_device[@]}" shell uiautomator dump "$dc_remote" >/dev/null
"${dc_device[@]}" exec-out cat "$dc_remote" > "$dc_xml"
xmllint --noout "$dc_xml"
dc_xpath() { xmllint --xpath "$1" "$dc_xml" 2>/dev/null; }
dc_panel="//node[@package='$dc_package' and (@content-desc='Painel Central' or @content-desc='Painel 5 círculos')]"
[[ "$(dc_xpath "count($dc_panel)")" == 1 ]] || { printf 'Painel Performance único não encontrado.\n' >&2; exit 1; }
[[ "$(dc_xpath "count($dc_panel//node[starts-with(@content-desc,'Mostrador: ')])")" == 5 ]] || { printf 'Os cinco instrumentos não estão na árvore.\n' >&2; exit 1; }
[[ "$(dc_xpath "count($dc_panel/descendant-or-self::node[@scrollable='true'])")" == 0 ]] || { printf 'Scroll inesperado dentro do painel.\n' >&2; exit 1; }
[[ "$(dc_xpath "count($dc_panel//node[@content-desc='Instrumento suplementar: BOOST'])")" == 1 ]] || { printf 'O instrumento gráfico de boost não está na árvore.\n' >&2; exit 1; }
dc_panel_bounds="$(dc_xpath "string($dc_panel/@bounds)")"
for dc_title in CONTEXTO VELOCIDADE MOTOR TEMPERATURAS COMBUSTÍVEL; do
  dc_node="$dc_panel//node[@content-desc='Mostrador: $dc_title']"
  [[ "$(dc_xpath "count($dc_node)")" == 1 ]] || { printf 'Instrumento ausente/duplicado: %s\n' "$dc_title" >&2; exit 1; }
  dc_bounds="$(dc_xpath "string($dc_node/@bounds)")"
  awk -v panel="$dc_panel_bounds" -v dial="$dc_bounds" 'BEGIN {
    gsub(/[\[\],]/," ",panel); gsub(/^ +| +$/,"",panel); split(panel,p,/ +/)
    gsub(/[\[\],]/," ",dial); gsub(/^ +| +$/,"",dial); split(dial,d,/ +/)
    if(d[1]<p[1] || d[2]<p[2] || d[3]>p[3] || d[4]>p[4] || d[3]<=d[1] || d[4]<=d[2]) exit 1
    width=d[3]-d[1]; height=d[4]-d[2]; if(width-height>2 || height-width>2) exit 1
  }' || { printf 'Bounds inválidos ou círculo cortado: %s %s\n' "$dc_title" "$dc_bounds" >&2; exit 1; }
  printf '%s %s\n' "$dc_title" "$dc_bounds"
done
dc_boost_bounds="$(dc_xpath "string($dc_panel//node[@content-desc='Instrumento suplementar: BOOST']/@bounds)")"
awk -v motor="$(dc_xpath "string($dc_panel//node[@content-desc='Mostrador: MOTOR']/@bounds)")" -v boost="$dc_boost_bounds" 'BEGIN {
  gsub(/[\[\],]/," ",motor); gsub(/^ +| +$/,"",motor); split(motor,m,/ +/)
  gsub(/[\[\],]/," ",boost); gsub(/^ +| +$/,"",boost); split(boost,b,/ +/)
  if(b[1]<m[1] || b[2]<m[2] || b[3]>m[3] || b[4]>m[4] || b[3]-b[1]<40 || b[4]-b[2]<40) exit 1
}' || { printf 'Instrumento BOOST cortado ou pequeno demais: %s\n' "$dc_boost_bounds" >&2; exit 1; }
printf 'BOOST %s\n' "$dc_boost_bounds"
"${dc_device[@]}" exec-out screencap -p > "$dc_png"
printf 'PASS: 5 instrumentos; bounds dentro do painel; sem scroll.\nModelo: %s; rotation=%s\nPNG: %s\nXML: %s\n' \
  "$(dc_xpath "string($dc_panel/@content-desc)")" "$(dc_xpath 'string(/hierarchy/@rotation)')" "$dc_png" "$dc_xml"
# Bounds cannot detect system overlays or actual glyph clipping: inspect the PNG as well.
