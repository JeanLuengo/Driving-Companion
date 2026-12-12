#!/usr/bin/env bash
set -euo pipefail

dc_project_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
dc_android_root="$dc_project_root/android-app"
dc_brew_jdk="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"

if [[ ! -x "$dc_android_root/gradlew" ]]; then
  echo "Gradle Wrapper não encontrado em $dc_android_root" >&2
  exit 1
fi

if [[ -z "${JAVA_HOME:-}" && -x "$dc_brew_jdk/bin/java" ]]; then
  dc_java_home="$dc_brew_jdk"
elif [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
  dc_java_home="$JAVA_HOME"
else
  echo "Defina JAVA_HOME para um JDK 17 compatível (ou instale openjdk@17 via Homebrew)." >&2
  exit 1
fi

cd "$dc_android_root"
env JAVA_HOME="$dc_java_home" ./gradlew test assembleDemoDebug assembleRealDebug lintDemoDebug lintRealDebug --console=plain
