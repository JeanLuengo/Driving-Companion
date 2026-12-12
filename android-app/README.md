# Driving Companion — protótipo Android

O módulo Kotlin/Compose tem variantes `demo` e `real`. O build real é experimental. Inclui seleção de adaptador Bluetooth Classic, serviço em primeiro plano, telemetria Mode 01, diagnóstico somente leitura e FFT digital opt-in da mixagem de saída. A simulação TCP local é exclusiva de debug. O layout é salvo, sem histórico persistente de telemetria. Não há integração completa de player nem validação em veículo.

## Parâmetros provisórios

`com.example.drivingcompanion`, `minSdk 26`, `target/compileSdk 37`, AGP 9.4, Kotlin 2.3.21 e Compose BOM 2026.08.00. Package/minSdk não são decisões aprovadas. As versões seguem a documentação Android consultada em 2026-09-08.

## Ambiente

Na raiz do repositório, configure `JAVA_HOME` para o JDK 17, `ANDROID_HOME` para um SDK com `platforms;android-37.0` e `build-tools;36.0.0`, e rode `./scripts/verify-android.sh`. Para o APK de release sem assinatura, use `./gradlew assembleRealRelease` neste diretório.

As integrações TCP são opt-in. Veja [roteiro de emulação](../OBD_EMULATOR_VALIDATION.md) e [manutenção](../MANUTENCAO.md). O resultado por revisão está em [progresso](../IMPLEMENTATION_PROGRESS.md).
