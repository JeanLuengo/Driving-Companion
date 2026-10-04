# Driving Companion — protótipo Android

Esqueleto reversível da primeira fatia proposta em `ImplementationReadiness.md`: Compose, Home e estados simulados. Não há Bluetooth, OBD, mídia real, persistência ou engines.

## Parâmetros provisórios

`com.example.drivingcompanion`, `minSdk 26`, `target/compileSdk 37`, AGP 9.4, Kotlin 2.3.21 e Compose BOM 2026.08.00. Package/minSdk não são decisões aprovadas. As versões seguem a documentação Android consultada em 2026-09-08.

## Ambiente

JDK 17: `/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`. Android SDK Platform 37.0, Build Tools 36.0.0 e Platform Tools foram instalados em `/opt/homebrew/share/android-commandlinetools`.

Execute com `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew test`.
