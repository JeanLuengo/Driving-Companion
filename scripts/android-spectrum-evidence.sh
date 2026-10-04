#!/usr/bin/env bash
set -euo pipefail

dc_package='com.example.drivingcompanion'
dc_interval=5
dc_duration="${1:-30}"
dc_adb="$(command -v adb || true)"

usage() {
  printf 'Uso: %s [duração_segundos (1..120; padrão 30)]\n' "${0##*/}" >&2
}

if (($# > 1)) || [[ ! "$dc_duration" =~ ^[0-9]+$ ]] || ((dc_duration < 1 || dc_duration > 120)); then
  usage
  exit 2
fi

if [[ -z "$dc_adb" && -x /opt/homebrew/share/android-commandlinetools/platform-tools/adb ]]; then
  dc_adb=/opt/homebrew/share/android-commandlinetools/platform-tools/adb
fi
if [[ -z "$dc_adb" || ! -x "$dc_adb" ]]; then
  printf 'Erro: adb não encontrado.\n' >&2
  exit 1
fi

dc_device_output="$("$dc_adb" devices)"
dc_authorized=()
dc_unauthorized=()
while IFS=$'\t' read -r dc_id dc_state; do
  [[ -n "$dc_id" && "$dc_id" != 'List of devices attached' ]] || continue
  case "$dc_state" in
    device) dc_authorized+=("$dc_id") ;;
    unauthorized) dc_unauthorized+=("$dc_id") ;;
  esac
done <<< "$dc_device_output"

if ((${#dc_authorized[@]} != 1)) || ((${#dc_unauthorized[@]} != 0)); then
  printf 'Erro: é necessário exatamente um dispositivo ADB autorizado e nenhum não autorizado (autorizados: %s; não autorizados: %s).\n' \
    "${#dc_authorized[@]}" "${#dc_unauthorized[@]}" >&2
  exit 1
fi

dc_serial="${dc_authorized[0]}"
dc_device=("$dc_adb" -s "$dc_serial")
dc_packages="$("${dc_device[@]}" shell pm list packages "$dc_package" 2>/dev/null | tr -d '\r' || true)"
if ! printf '%s\n' "$dc_packages" | grep -Fxq "package:$dc_package"; then
  printf 'Erro: app %s não está instalado no dispositivo %s.\n' "$dc_package" "$dc_serial" >&2
  exit 1
fi

# O identificador é fixo e próprio do script para que o trap remova apenas este artefato.
dc_remote_xml="/data/local/tmp/drivingcompanion-spectrum-evidence-$$.xml"
dc_cleanup() {
  "${dc_device[@]}" shell rm -f "$dc_remote_xml" >/dev/null 2>&1 || true
}
trap dc_cleanup EXIT HUP INT TERM

dc_timestamp() {
  date '+%Y-%m-%dT%H:%M:%S%z'
}

# Reduz dumpsys a um estado conhecido e descarta todo o restante sem imprimir/salvar metadados.
dc_read_spotify_state() {
  local dc_sessions dc_status
  dc_sessions="$("${dc_device[@]}" shell dumpsys media_session 2>/dev/null || true)"
  dc_status="$(printf '%s\n' "$dc_sessions" | awk '
    /package=/{spotify=($0 ~ /package=com\.spotify\.music([[:space:]]|$)/)}
    spotify && /state=PlaybackState[[:space:]]*\{/{
      if ($0 ~ /state=PlaybackState[[:space:]]*\{state=(PLAYING\(3\)|3)([,[:space:]]|\})/) print "PLAYING"
      else if ($0 ~ /state=PlaybackState[[:space:]]*\{state=(PAUSED\(2\)|2)([,[:space:]]|\})/) print "PAUSED"
    }
  ' | tail -n 1)"
  case "$dc_status" in PLAYING|PAUSED) printf '%s' "$dc_status" ;; *) printf 'UNKNOWN' ;; esac
}

# uiautomator output exists only on device. Extract the aggregate diagnostics line, then delete it.
dc_read_mix() {
  local dc_xml dc_line dc_values
  dc_xml="$("${dc_device[@]}" shell uiautomator dump "$dc_remote_xml" 2>/dev/null >/dev/null && \
    "${dc_device[@]}" shell cat "$dc_remote_xml" 2>/dev/null | tr -d '\r' || true)"
  "${dc_device[@]}" shell rm -f "$dc_remote_xml" >/dev/null 2>&1 || true
  dc_line="$(printf '%s\n' "$dc_xml" | grep -oE 'Mixagem digital[^<"]*' | head -n 1 || true)"
  dc_values="$(printf '%s\n' "$dc_line" | sed -nE 's/.*Mixagem digital[^:]*:[[:space:]]*([0-9]+)[[:space:]]*\/[[:space:]]*([0-9]+).*pico[[:space:]]+([^[:space:]<]+).*/\1,\2,\3/p')"
  if [[ "$dc_values" =~ ^[0-9]+,[0-9]+,(sem|[0-9]+)$ ]]; then
    if [[ "$dc_values" == *,sem ]]; then
      printf '%s' "${dc_values%,sem},none"
    else
      printf '%s' "$dc_values"
    fi
  else
    printf ',,'
  fi
}

dc_cleanup
printf 'timestamp,state,energy,total,peak\n'
dc_start=$SECONDS
dc_previous_energy=''
dc_previous_total=''
dc_delta_energy=0
dc_delta_total=0
dc_samples=0

while :; do
  dc_elapsed=$((SECONDS - dc_start))
  ((dc_elapsed < dc_duration)) || break
  dc_state="$(dc_read_spotify_state)"
  dc_mix="$(dc_read_mix)"
  IFS=, read -r dc_energy dc_total dc_peak <<< "$dc_mix"
  printf '%s,%s,%s,%s,%s\n' "$(dc_timestamp)" "$dc_state" "$dc_energy" "$dc_total" "$dc_peak"

  if [[ "$dc_energy" =~ ^[0-9]+$ && "$dc_total" =~ ^[0-9]+$ ]]; then
    if [[ -n "$dc_previous_energy" ]]; then
      if ((dc_energy >= dc_previous_energy && dc_total >= dc_previous_total)); then
        dc_delta_energy=$((dc_delta_energy + dc_energy - dc_previous_energy))
        dc_delta_total=$((dc_delta_total + dc_total - dc_previous_total))
      fi
    fi
    dc_previous_energy="$dc_energy"
    dc_previous_total="$dc_total"
    dc_samples=$((dc_samples + 1))
  fi

  dc_elapsed=$((SECONDS - dc_start))
  ((dc_elapsed + dc_interval <= dc_duration)) || break
  sleep "$dc_interval"
done

printf 'summary,samples=%s,energy_difference=%s,total_difference=%s\n' \
  "$dc_samples" "${dc_delta_energy:-0}" "${dc_delta_total:-0}"
