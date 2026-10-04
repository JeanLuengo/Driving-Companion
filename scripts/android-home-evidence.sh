#!/usr/bin/env bash
set -euo pipefail
# Read-only inspection; run only after guarded navigation selects Home.
dc_tag="${1:-}"
[[ $# == 1 && "$dc_tag" =~ ^[a-z0-9-]+$ ]] || { printf 'Uso: bash %s <tag>\n' "${0##*/}" >&2; exit 2; }
dc_adb=/opt/homebrew/share/android-commandlinetools/platform-tools/adb
dc_serial="${ANDROID_SERIAL:-}"
if [[ -z "$dc_serial" ]]; then
  dc_serial="$("$dc_adb" devices | awk '$2=="device" {print $1}')"
  [[ -n "$dc_serial" && "$dc_serial" != *$'\n'* ]] || { printf 'Selecione um único aparelho autorizado.\n' >&2; exit 1; }
fi
dc_device=("$dc_adb" -s "$dc_serial")
dc_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
dc_output="$dc_root/evidence/$(date +%F)"
dc_xml="$dc_output/$dc_tag.xml"; dc_png="$dc_output/$dc_tag.png"
dc_remote="/data/local/tmp/dc-home-evidence-$$-${RANDOM}.xml"
[[ ! -e "$dc_xml" && ! -e "$dc_png" ]] || { printf 'Não sobrescrever evidência.\n' >&2; exit 1; }
trap '"${dc_device[@]}" shell rm -f "$dc_remote" >/dev/null 2>&1 || true' EXIT
dc_focus="$("${dc_device[@]}" shell dumpsys window | awk '/mCurrentFocus=/ && /com.example.drivingcompanion\// {print "app"}')"
[[ "$dc_focus" == app ]] || { printf 'O app não está focado.\n' >&2; exit 1; }
mkdir -p "$dc_output"
"${dc_device[@]}" shell uiautomator dump "$dc_remote" >/dev/null
"${dc_device[@]}" exec-out cat "$dc_remote" > "$dc_xml"
xmllint --noout "$dc_xml"
dc_xpath() { xmllint --xpath "$1" "$dc_xml" 2>/dev/null; }
dc_home="//node[@package='com.example.drivingcompanion' and @content-desc='Home musical']"
[[ "$(dc_xpath "count($dc_home)")" == 1 ]] || { printf 'Home única não encontrada.\n' >&2; exit 1; }
[[ "$(dc_xpath "count($dc_home/descendant-or-self::node[@scrollable='true'])")" == 0 ]] || { printf 'Home com scroll inesperado.\n' >&2; exit 1; }
dc_panel="$(dc_xpath "string($dc_home/@bounds)")"
for dc_title in BOOST 'TEMP. ÓLEO' 'TENSÃO ECU'; do
  dc_dial="$dc_home//node[@content-desc='Mostrador Home: $dc_title']"
  [[ "$(dc_xpath "count($dc_dial)")" == 1 ]] || { printf 'Mostrador ausente: %s\n' "$dc_title" >&2; exit 1; }
  dc_bounds="$(dc_xpath "string($dc_dial/@bounds)")"
  awk -v panel="$dc_panel" -v dial="$dc_bounds" 'BEGIN {
    gsub(/[\[\],]/," ",panel); gsub(/^ +| +$/,"",panel); split(panel,p,/ +/)
    gsub(/[\[\],]/," ",dial); gsub(/^ +| +$/,"",dial); split(dial,d,/ +/)
    w=d[3]-d[1]; h=d[4]-d[2]
    if(d[1]<p[1] || d[2]<p[2] || d[3]>p[3] || d[4]>p[4] || w<120 || h<120 || w-h>2 || h-w>2) exit 1
  }' || { printf 'Manômetro cortado ou sem altura: %s %s\n' "$dc_title" "$dc_bounds" >&2; exit 1; }
  printf '%s %s\n' "$dc_title" "$dc_bounds"
done
"${dc_device[@]}" exec-out screencap -p > "$dc_png"
printf 'PASS: Home sem scroll; três manômetros quadrados e visíveis. rotation=%s\nPNG: %s\nXML: %s\n' \
 "$(dc_xpath 'string(/hierarchy/@rotation)')" "$dc_png" "$dc_xml"
