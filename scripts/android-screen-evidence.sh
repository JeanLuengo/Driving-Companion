#!/usr/bin/env bash
set -euo pipefail
# Read-only snapshot of a known app screen. Does not navigate or click.
dc_tag="${1:-}"; dc_heading="${2:-}"
[[ $# == 2 && "$dc_tag" =~ ^[a-z0-9-]+$ ]] || { printf 'Uso: bash %s <tag> <heading>\n' "${0##*/}" >&2; exit 2; }
case "$dc_heading" in MÚSICA|NAVEGAÇÃO|MAIS|SAÚDE|ECONOMIA|Configurações|'Scanner OBD-II') ;; *) exit 2;; esac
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
dc_remote="/data/local/tmp/dc-screen-evidence-$$-${RANDOM}.xml"
[[ ! -e "$dc_xml" && ! -e "$dc_png" ]] || { printf 'Não sobrescrever evidência.\n' >&2; exit 1; }
trap '"${dc_device[@]}" shell rm -f "$dc_remote" >/dev/null 2>&1 || true' EXIT
dc_focus="$("${dc_device[@]}" shell dumpsys window | awk '/mCurrentFocus=/ && /com.example.drivingcompanion\// {print "app"}')"
[[ "$dc_focus" == app ]] || { printf 'O app não está focado.\n' >&2; exit 1; }
mkdir -p "$dc_output"
"${dc_device[@]}" shell uiautomator dump "$dc_remote" >/dev/null
"${dc_device[@]}" exec-out cat "$dc_remote" > "$dc_xml"
xmllint --noout "$dc_xml"
dc_count="$(xmllint --xpath "count(//node[@package='com.example.drivingcompanion' and @text='$dc_heading' and not(ancestor-or-self::node[@clickable='true'])])" "$dc_xml")"
[[ "$dc_count" == 1 ]] || { printf 'Heading único não encontrado: %s\n' "$dc_heading" >&2; exit 1; }
"${dc_device[@]}" exec-out screencap -p > "$dc_png"
printf 'PASS: heading %s. rotation=%s\nPNG: %s\nXML: %s\n' "$dc_heading" \
 "$(xmllint --xpath 'string(/hierarchy/@rotation)' "$dc_xml")" "$dc_png" "$dc_xml"
