# Checkpoint de implementação

> Registro histórico de 2026-09-09, preservado para rastreabilidade. Estado atual (Android 0.1.9, 2026-10-01): [IMPLEMENTATION_PROGRESS.md](IMPLEMENTATION_PROGRESS.md) e [ROADMAP_STATUS.md](ROADMAP_STATUS.md). A lista abaixo não descreve a instalação atual nem fecha checkpoints de hardware.

Atualizado: 2026-09-09 -03.

## Concluído

- 12 fases documentais redigidas e revisadas; 171 arquivos Markdown sem links locais quebrados na última auditoria registrada.
- JDK OpenJDK 17.0.20.1 instalado via Homebrew.
- Android Command-line Tools, Platform 37.0, Build Tools 36.0.0 e Platform Tools instalados.
- Gradle Wrapper 9.6.0 criado.
- Protótipo Kotlin/Compose com Home, barra de estado da condução, espectro simulado, mídia simulada, três instrumentos e navegação entre áreas.
- Modelo/reducer puro de sessão com capacidades independentes de rádio, OBD e mídia.
- Gateways de plataforma e controlador de atualização com implementações fixas para testes, sem acesso real ao hardware.
- Gateway Android de pré-requisitos OBD: suporte Bluetooth, `BLUETOOTH_CONNECT` e adaptador ligado; sem descoberta ou conexão real.
- Tela Android de Configurações consulta o pré-requisito OBD e solicita `BLUETOOTH_CONNECT` somente após ação do usuário.
- Preview web local em `web-preview/` para validar visual, navegação e interações sem hardware.
- Home do preview com Driving Vibe automático (Eco, Cruise, Sport e Attack), trocas de marcha, shift lights, espectro de 20 Hz a 20 kHz e instrumentos sincronizados com a telemetria simulada.
- Aba Música com metadados de faixa, artista, álbum, ano e duração, controles anterior/reprodução/próxima e playlist selecionável. O som é sintetizado localmente com Web Audio API.
- Aba Navegação com rota e mapa fictícios, orientação de conversão em destaque, ETA/distância, busca de endereço, provedor pareado alternável entre Google Maps e Waze, mini player e leituras compactas dos instrumentos.
- Aba Performance com painel de cinco instrumentos inspirado no Porsche 911 GT3 RS: horário/temperatura, velocímetro de 0–300 km/h, conta-giros central de 0–10 mil RPM com marcha, pneus/estado e combustível/autonomia. Escalas e ponteiros crescem da esquerda para a direita e compartilham a mesma fonte de telemetria. O controle externo Horizontal usa a API de orientação quando disponível e possui fallback visual.
- Aba Diagnóstico com anomalias em destaque, manutenção prevista, scan simulado e tabela de PIDs/DTCs.
- Barra inferior com Home, Música, Navegação, Performance e Mais; o hub Mais concentra Configurações e Diagnóstico, enquanto Navegação permanece na barra inferior.
- Configurações com formulário de perfil, dispositivo OBD-II fictício, busca/conexão simuladas e chaves de permissões para validação de interface.
- Persistência web de nome, veículo e unidade em `dc-profile`, estado da conexão simulada em `dc-device-connected` e permissões em `dc-permissions`. Scan, mídia, rota e telemetria não persistem após recarregar.
- Teste E2E headless em `web-preview/e2e-check.mjs` cobrindo as cinco entradas, playlist, mapa, scan, Performance, perfil, unidade e bloqueio por permissão Bluetooth.
- `./gradlew test`, `assembleDebug` e `lintDebug` concluídos com sucesso no checkpoint Android anterior; 6 testes unitários, 0 falhas.
- ADB iniciado no checkpoint anterior, mas nenhum aparelho estava conectado.

## Artefatos

- Preview web: `web-preview/index.html`.
- APK: `android-app/app/build/outputs/apk/debug/app-debug.apk`.
- Lint: `android-app/app/build/reports/lint-results-debug.html`.

## Provisório

- package/application ID `com.example.drivingcompanion`;
- `minSdk 26`, `compileSdk/targetSdk 37`;
- versões de toolchain registradas no catálogo;
- rotas, músicas, leituras, diagnósticos, dispositivos e conteúdo visual simulados;
- ações de Bluetooth/OBD-II no preview representam somente estados de interface.

## Não implementado

- conexão Bluetooth/OBD-II real;
- leitura real de sensores, PIDs, DTCs ou giroscópio;
- mídia externa ou integração real com Spotify/YouTube;
- navegação por GPS ou provedor de mapas real;
- persistência de scanner, rota, reprodução ou telemetria;
- foreground service, engines, notificações e teste Android em aparelho físico.

## Executar o preview web

```text
cd outputs/DrivingCompanion/web-preview
python3 -m http.server 4173
```

Abra <http://localhost:4173/> e valide as cinco entradas inferiores. Performance e Configurações ficam dentro de **Mais**. Para conferir persistência, salve o perfil, altere conexão/permissões, recarregue e verifique os estados. Para a regressão automatizada, execute `node e2e-check.mjs` com o servidor ativo.

## Retomar validação Android

```text
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
cd outputs/DrivingCompanion/android-app
./gradlew test assembleDebug lintDebug
```

Próximo passo do produto: validar o preview com usuários e, em paralelo, testar o APK em aparelho físico. A integração real deve começar por descoberta/seleção de dispositivo pareado e manter a conexão OBD bloqueada até identificar e validar o adaptador.
