# CP-0A — ensaio do espectro digital e compatibilidade OBD

Status: **ensaio Android em andamento; CP-0A não aprovado**. O ciclo tocando/pausado/tocando foi observado no POCO/Bluetooth; ainda faltam repetibilidade entre versões/rotas, prova de isolamento da faixa e viabilidade iOS/OBD.

## Registro parcial — 2026-09-29

- POCO conectado e autorizado via ADB; o aparelho reportou Android 16/API 36 e modelo `2412DPC0AG`. O Spotify `com.spotify.music` está instalado, versão `9.1.84.2231`.
- `test`, `assembleDemoDebug`, `assembleRealDebug`, `lintDemoDebug` e `lintRealDebug` passaram antes da tentativa de instalação. Isso comprova build e testes locais, não captura de áudio no POCO.
- A instalação ADB da variante `real` retornou `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`. `pm list packages` não encontrou o app após essa tentativa.
- Como alternativa consentida, o APK foi copiado para `Downloads/DrivingCompanion-real-debug.apk` para instalação manual com confirmação no aparelho. SHA-256 local e do arquivo no telefone coincidem: `f84c6e98caf369abc363de43701053896d16f09796eec170abdd2c527fafa845`.
- Instalação manual, permissão de áudio, reprodução/pause do Spotify, FFT e OBD **ainda não foram testados**. Não registrar CP-0A como aprovado com essa evidência parcial.

## Registro no aparelho — 2026-09-30

- O usuário instalou manualmente o APK `real` no POCO; `pm path` confirmou `com.example.drivingcompanion` instalado e o processo abriu. `RECORD_AUDIO` consta como permitido somente em primeiro plano (`appops: foreground`). O Android fornece essa permissão ao `Visualizer(0)`; o aplicativo não usa o microfone como fonte do espectro.
- O Spotify informou `PLAYING(3)` via MediaSession. O usuário confirmou que a faixa estava **audível no fone Bluetooth**; volume de mídia observado: 8/30. Com o Driving Companion em primeiro plano, o usuário ativou manualmente o espectro.
- A tela mostrou 836/836 quadros com energia e pico de 46 Hz; cerca de 12 segundos depois, 1682/1682 e pico de 93 Hz. Um registro posterior mostrou 2918/2919 e pico de 46 Hz, com barras de FFT visíveis. Isso comprova callback/energia da **mixagem digital** nesse aparelho e rota enquanto o Spotify tocava, mas não identifica o Spotify como fonte única.
- Os toques remotos enviados por `adb shell input tap` não produziram alteração observável na UI neste ensaio; **a navegação por `adb shell input keyevent` funciona**. `Tab` focou os controles, `Enter` acionou “Desativar” e “Ativar”, e o dump de UI confirmou `Captura digital parada` → `Captura digital ativa` sem toque do usuário. Não inferir falha de captura a partir do contador antigo de 0/7942 visto antes do acionamento.
- Após o ciclo acima, o novo `real` APK foi instalado com `adb install -r` e abriu no POCO. A UI exibiu “Espectro digital inativo” e “Captura digital parada”; o menu de duas linhas ficou legível. O usuário ativou o espectro no APK atualizado e a tela mostrou 522/522 → 2744/2888 quadros com energia enquanto o Spotify informou `PLAYING(3)`, confirmando o caminho de FFT no novo build. A condição pausado/retomado ainda não foi repetida nesse build.
- Um ajuste visual adicional criou margem entre a base das barras e o texto de permissão. Esse segundo build de 2026-09-30 também foi instalado via ADB; SHA-256 do APK local, instalado e em `Downloads/DrivingCompanion-real-debug-20260930.apk`: `5de8fb5896b3f4614c73a668e403386cd24d70b4fc19676d04b7228b2e5e8b44`. A margem ainda precisa de inspeção visual com a captura ativa.
- Com o app mantido em primeiro plano, o usuário pausou pelo fone. MediaSession passou a `PAUSED(2)`. A tela mostrou 3395/4459 quadros com energia e, cerca de 10 segundos depois, 3395/4981: 522 novos quadros, **nenhum com energia**, e último pico “sem pico”. Isso é forte evidência de correlação tocando/pausado nessa rota, não de isolamento da fonte.
- Após o usuário retomar pelo fone, MediaSession voltou a `PLAYING(3)`. A tela mostrou 5614/10094 com pico de 421 Hz e, cerca de 12 segundos depois, 6214/10703 com pico de 140 Hz: 600 dos 609 quadros novos tiveram energia. O ciclo **tocando → pausado → tocando** ficou correlacionado com a FFT da mixagem digital no POCO/Bluetooth.
- No APK com a margem visual ajustada, o teste automatizado de botões parou a captura em 0/46546 e a reiniciou em 0/24, sempre com confirmação explícita da UI. O script `scripts/android-spectrum-evidence.sh` mediu Spotify `PAUSED(2)` e 0/843 → 0/1121 (+0/+278) no mesmo app. Uma tentativa de retomar o Spotify por comando de mídia marcou `PLAYING(3)` por curto período, mas voltou a `PAUSED(2)` antes da nova amostragem; por isso **não há novo ciclo tocando/pausado completo neste último APK**. Não atribuir essa pausa à captura sem evidência de causa.
- O espelhamento `scrcpy --mouse=uhid` foi encerrado depois de capturar o ponteiro do Mac. ADB e a UI do app continuaram responsivos. Para automação deste POCO, preferir navegação por teclado ADB; não insistir em toques `input tap` que retornam sucesso sem agir.
- Foi preparado um APK separado de instrumentação (`SpectrumButtonProbe`) que testa os dois botões via acessibilidade; o build passou, mas a primeira instalação do **novo pacote de teste** foi recusada pelo HyperOS com `INSTALL_FAILED_USER_RESTRICTED`. Esse teste ainda não foi executado no aparelho. O código de instrumentação não integra o APK de produção.
- **Gate de política:** o [Spotify Android SDK](https://developer.spotify.com/documentation/android) documenta controle/metadados, não fornecimento de PCM/FFT. A [Spotify Developer Policy, itens III.6 e III.13](https://developer.spotify.com/policy) restringe sincronização de gravações com mídia visual e análise de Spotify Content. Não há autorização específica documentada para este visualizador; a aplicabilidade ao desenho proposto exige esclarecimento escrito do Spotify antes de integrar o SDK ou distribuir o produto. Isto não é conclusão jurídica sobre o protótipo local.
- **Pendente:** repetir ciclos/rotas e verificar outras fontes. O ensaio não satisfaz um eventual requisito de isolamento exclusivo da faixa do Spotify, nem conclui iOS ou OBD real.

## Android de referência

- Aparelho informado: POCO X7 Pro, Android 16, HyperOS 3.3.302.0. Confirmar versão exibida pelo aparelho no dia do teste.
- Instalar a variante `real`, nunca a `demo`. Registrar versão do APK, versão do Spotify, rota de áudio (alto-falante/fone/Bluetooth do rádio), data e resultado da permissão `RECORD_AUDIO`.
- O código usa `Visualizer(0)` para a **mixagem de saída digital**, não o microfone. A API exige `RECORD_AUDIO` mesmo assim; esse nome de permissão não significa que o app esteja lendo o microfone. O `Visualizer` fornece FFT parcial de baixa qualidade e **não identifica qual aplicativo gerou cada amostra**. [Contrato oficial do Visualizer](https://developer.android.com/reference/android/media/audiofx/Visualizer).

### Procedimento de áudio

1. Fechar ou silenciar outras fontes de áudio. Com o Spotify parado, abrir o Driving Companion, conceder a permissão e ativar o espectro por 30 segundos. Anotar `quadros com energia / quadros totais` e o último pico exibido. Não copiar buffers nem gravar áudio.
2. Abrir o Spotify e iniciar uma faixa. Voltar ao Driving Companion; como a implementação atual encerra a captura ao sair do app, ativar o espectro novamente. Aguardar 30 segundos e anotar os mesmos campos.
3. Repetir parado/tocando pelo menos três vezes, com volume anotado. Repetir com a saída Bluetooth do rádio. Uma captura sem mudança entre parado/tocando, sem quadros, ou com erro de permissão **não** valida a integração.
4. Registrar screenshots apenas dos indicadores técnicos e estados do app, sem dados de conta, nome da faixa, notificações ou identificadores Bluetooth. Registrar se as barras acompanham pausas/retomadas e se houve travamento.

Correlação com reprodução do Spotify é evidência **candidata**, não prova de isolamento: `Visualizer(0)` mede a mixagem, inclusive sons de outros aplicativos. O piso de ruído e a cadência exibidos são provisórios até medição no POCO. O app não deve rotular a integração Spotify como concluída com base só nos testes unitários.

| Tentativa | Spotify parado/tocando | Saída/volume | Quadros com energia/total | Pico Hz | Erro/observação |
| --- | --- | --- | --- | --- | --- |
| 1 | Tocando; usuário confirmou áudio audível | Fone Bluetooth, 8/30 | 836/836 → 1682/1682 (~12 s) → 2918/2919 | 46 → 93 → 46 | Barras FFT visíveis; captura de mixagem, origem exclusiva não demonstrada |
| 2 | Pausado (`PAUSED(2)`) | Fone Bluetooth, 8/30 | 3395/4459 → 3395/4981 (~10 s; +0/+522) | sem pico | Captura continuou, energia cessou |
| 3 | Retomado (`PLAYING(3)`) | Fone Bluetooth, 8/30 | 5614/10094 → 6214/10703 (~12 s; +600/+609) | 421 → 140 | Energia retornou sem sair do app |

## iOS e adaptador OBD

- Registrar iPhone/versão iOS de referência antes de testar. Os SDKs atuais do Spotify oferecem controle/metadados, não acesso documentado aos buffers digitais da faixa; não substituir por microfone, gráfico simulado ou metadados. [Spotify iOS SDK](https://developer.spotify.com/documentation/ios), [Apple ReplayKit](https://developer.apple.com/documentation/replaykit).
- As APIs públicas consultadas do ReplayKit descrevem amostras `audioApp` como áudio originado do próprio app e `audioMic` como microfone; não documentam um app comum obtendo diretamente o áudio digital do Spotify em outro app. Um ensaio separado com iPhone e consentimento de captura poderia comparar um tom gerado no app de teste com Spotify em segundo plano, microfone desligado, registrando somente tipo/contagem/RMS dos buffers. A API de Broadcast Extension consultada está marcada como depreciada; um resultado pontual não provaria suporte estável nem permissão de distribuição. [Apple ReplayKit](https://developer.apple.com/documentation/replaykit/rpscreenrecorder), [RPBroadcastSampleHandler](https://developer.apple.com/documentation/replaykit/rpbroadcastsamplehandler).
- Identificar marca, modelo, revisão, firmware e transporte do adaptador OBD genérico. Bluetooth Classic sem caminho MFi/External Accessory não deve ser presumido compatível com iOS; BLE precisa de serviço/características GATT e protocolo documentados. [Apple External Accessory](https://developer.apple.com/documentation/externalaccessory), [Apple Core Bluetooth](https://developer.apple.com/documentation/corebluetooth).
- O CP-0A só pode avançar quando houver caminho permitido e medido para áudio digital exigido **e** OBD nas duas plataformas, ou quando o proprietário alterar explicitamente o requisito. Registrar incompatibilidade significa **bloqueio**, não aceite.
