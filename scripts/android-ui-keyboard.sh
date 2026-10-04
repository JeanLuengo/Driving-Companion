#!/usr/bin/env bash
set -euo pipefail

# Compatibility entry point: capture is now automatic in the visible real app.
# Never bypass Android permission dialogs or send obsolete capture-toggle events.
if (($# == 1)) && [[ "$1" == status ]]; then
  dc_script_dir="$(cd -- "$(dirname -- "$0")" && pwd)"
  exec bash "$dc_script_dir/android-app-control.sh" status
fi
if (($# == 1)) && [[ "$1" == activate-spectrum || "$1" == deactivate-spectrum ]]; then
  printf 'O espectro é automático enquanto o app está visível. Os controles de ativar/desativar foram removidos. Use status para inspecionar; permissões exigem consentimento no Android.\n' >&2
  exit 2
fi
printf 'Uso: %s status\n' "${0##*/}" >&2
exit 2
