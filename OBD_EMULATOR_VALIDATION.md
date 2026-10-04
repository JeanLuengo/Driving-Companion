# Validação OBD com ELM327-emulator

Atualizado: 2026-10-01. Este roteiro exercita o protocolo ELM327 e a telemetria do Android; **não** aprova Bluetooth, adaptador físico, veículo ou iOS.

## Fonte e isolamento

- Projeto de referência: [Ircama/ELM327-emulator](https://github.com/Ircama/ELM327-emulator), commit `dd3b1d2b19368875830ea8c86cea070040c26caf` (v4.0.0 instalada neste ambiente).
- O clone e o ambiente Python ficam em `work/elm327-emulator-upstream` e `work/elm327-venv`, fora do código do app. O repositório upstream declara licença CC BY-NC-SA 4.0. Não incorporar/distribuir seu código com o produto sem revisão de licença, sobretudo em cenário comercial.
- O teste usa TCP somente em `127.0.0.1` do Mac. O APK `realDebug` acessa `127.0.0.1:35000` do telefone via `adb reverse`. O APK `realRelease` não inclui a implementação TCP nem a permissão `INTERNET`.

## Preparar o Mac

Na raiz deste workspace:

```sh
git clone https://github.com/Ircama/ELM327-emulator.git work/elm327-emulator-upstream
git -C work/elm327-emulator-upstream checkout dd3b1d2b19368875830ea8c86cea070040c26caf
python3 -m venv work/elm327-venv
work/elm327-venv/bin/python -m pip install ./work/elm327-emulator-upstream
```

Se o clone/venv já existir, reutilize-os; não é necessário reinstalar. Em terminais separados:

```sh
work/elm327-venv/bin/python -m elm -n 35000 -i 127.0.0.1 -s car
work/elm327-venv/bin/python -m elm -n 35002 -i 127.0.0.1 -s car
work/elm327-venv/bin/python -m elm -n 35001 -i 127.0.0.1 -s engineoff
```

Confirme com `lsof -nP -iTCP:35000 -iTCP:35001 -iTCP:35002 -sTCP:LISTEN`. Se estiverem ocupadas, identifique o mesmo processo antes de abrir outra instância; ele pode ter sobrevivido ao bloqueio do Mac. Preserve **35000 para o POCO** e use **35002 para testes no host**. `car` aceita um cliente por vez; concorrência na porta do telefone pode esgotar o tempo sem indicar defeito do parser.

## Testes automatizados

Execute em `outputs/DrivingCompanion/android-app`:

```sh
env JAVA_HOME=/opt/homebrew/opt/openjdk@17 ELM327_EMULATOR_PORT=35002 ELM327_EMULATOR_ENGINEOFF_PORT=35001 ./gradlew :app:testRealDebugUnitTest :app:testDemoDebugUnitTest :app:assembleRealDebug :app:assembleDemoDebug :app:assembleRealRelease :app:lintRealDebug :app:lintDemoDebug
```

`Elm327EmulatorIntegrationTest` cobre handshake/PIDs, uma amostra, **20 amostras consecutivas com MAP variando**, 20 ticks virtuais do scheduler adaptativo e cenário `engineoff` sem telemetria inventada. `LocalObdSimulatorGatewayIntegrationTest` cobre o transporte TCP exato do APK debug. Os casos de integração são opt-in e pulam quando as variáveis de ambiente não estão definidas. Em 2026-09-30 às 17:54, `realDebug` tests/build, `demoDebug` tests, `realRelease` build e `lintRealDebug` passaram; os XML registram 51 casos real (50 passaram, 1 pulou) e 50 demo (49 passaram, 1 pulou). O caso pulado foi `engineoff` sem porta configurada. Não houve nova execução de build neste registro.

Registro posterior, 2026-10-01: a última invocação passou `assembleRealDebug`, `assembleDemoDebug`, `assembleRealRelease`, real/demo unit tests e real/demo lint, com `car` auxiliar 35002 e `engineoff` 35001. XML: real 74 casos/73 passaram/1 pulou, demo 73/73/0, sem falhas ou erros. O único skip foi o gateway debug real de endereço fixo 35000, intencionalmente reservado ao aparelho; os quatro casos `car`/`engineoff` passaram por variante. Quatro casos de relógio de renderização foram acrescentados. Isto não é aprovação de todos os gates ou de Bluetooth.

O caso adaptativo usa relógio virtual: em 20 ticks, observou 20 consultas MAP e tensão, 7 barométricas e nenhuma de óleo. Isso confirma seleção e qualificação no simulador; não mede intervalo físico de polling nem latência de ECU.

Para validar amostras repetidas **sem interromper o app**, mantenha o telefone na porta 35000 e abra outra instância `car` local na porta 35002. Em `android-app`, execute:

```sh
env JAVA_HOME=/opt/homebrew/opt/openjdk@17 ELM327_EMULATOR_PORT=35002 ./gradlew :app:testRealDebugUnitTest --tests 'com.example.drivingcompanion.Elm327EmulatorIntegrationTest' --rerun-tasks
```

Em 2026-09-30, os casos `car` passaram, incluindo a amostragem sequencial e a aquisição agendada; `engineoff` foi pulado porque sua porta não foi informada. A conexão de teste auxiliar foi encerrada. Relatos anteriores de conexão do POCO na porta 35000 descrevem apenas aquele momento e não indicam sessão ainda ativa. Isso não equivale aos 20 ciclos **Bluetooth reais** exigidos pelo CP-2.

## Teste no POCO pelo USB

Use o `adb` do SDK configurado em `android-app/local.properties`:

```sh
/opt/homebrew/share/android-commandlinetools/platform-tools/adb devices -l
/opt/homebrew/share/android-commandlinetools/platform-tools/adb reverse tcp:35000 tcp:35000
/opt/homebrew/share/android-commandlinetools/platform-tools/adb install -r app/build/outputs/apk/real/debug/app-real-debug.apk
```

Abra `com.example.drivingcompanion`, entre em **Mais → Config.** e acione **Conectar simulador OBD**. **Home** mostra BOOST/óleo/tensão ECU; **Performance** mostra velocidade, RPM, temperaturas, combustível e contexto. Música é outro destino, não a antiga Home. Leituras dependem do catálogo; óleo/ambiente podem ser **Não suportado**, e zero medido é válido. A configuração distingue “Teste local via USB/ADB · não valida Bluetooth”. Segundo plano encerra o simulador, sem foreground service; mudança de orientação não o desconecta. Para repetir, volte ao app e conecte novamente.

No POCO X7 Pro em 2026-09-30, `adb reverse` foi estabelecido e um APK debug foi instalado via `adb install -r`; a UI mostrou “OBD conectado; leituras em atualização” e a Home exibiu BOOST variável, tensão ECU e óleo “Não suportado”. São leituras **do cenário simulado**, não do carro. Desconectar pela UI e mandar o app ao segundo plano fecharam a conexão TCP; uma tentativa sem túnel apresentou erro claro e limpou o aviso de simulação. Isto é evidência histórica de telefone e transporte USB. O hash `53b1a02d…bb2234` identifica a versão então instalada, que é antiga em relação ao APK local atual.

**Estado registrado em 2026-10-01, 12:01 America/Sao_Paulo:** o mesmo emulador principal `car` 35000 permanece preservado (PID 9895). O POCO recebeu `0.1.4-prototype` (versionCode 5); metadados e SHA-256 instalado/local coincidiram: `b9ca6d37d2d9070bdfcbfbd5ab119d3bee6590d95e2b51522c265000e03f16ca`. Após uma interrupção USB, o usuário reconectou; reverse e handshake ELM v1.5 foram restabelecidos sem reiniciar o emulador. Os dois layouts nas duas orientações passaram em cinco instrumentos/bounds/sem scroll e inspeção visual. A escolha persistiu após force-stop/cold start; o simulador foi reconectado e o app deixado em 5 círculos/paisagem. Dez inspeções de 11:59:19 a 11:59:44 mostraram RPM/velocidade variáveis, incluindo RPM zero válido, sem aviso inválido/antigo; `lsof` confirmou cliente TCP estabelecido ao fim. Registros em `evidence/2026-10-01/VALIDATION_SUMMARY.md`. Se desconectar novamente, conferir o mesmo processo/porta e restaurar apenas o reverse/sessão do app. Não há validação do adaptador físico/Bluetooth/veículo.

**Conferência final, 2026-10-01 às 12:14:** uma sessão intermediária encerrou (READY/Desconectado, causa não capturada). O usuário restabeleceu a conexão manualmente; UI com SIMULAÇÃO/leituras e TCP ESTABLISHED no mesmo PID 9895 foram confirmados. Nenhuma nova sessão foi iniciada pela automação após essa confirmação. O painel final 5 círculos/paisagem/Relógio foi capturado; não inferir estabilidade contínua. Ao sair do app, a política debug de `onStop` pode desconectar o simulador.

Somente quando o usuário terminar a simulação:

```sh
/opt/homebrew/share/android-commandlinetools/platform-tools/adb reverse --remove tcp:35000
```

Encerre os processos Python ainda ativos com `Ctrl-C` nos terminais em que foram iniciados. O encaminhamento USB e o processo local não são necessários para o uso normal do app.

## Limite de validação e próximo gate

O upstream oferece Bluetooth SPP nativo (`-w`), mas neste Mac a tentativa falhou antes da conexão do telefone: `Cannot publish the macOS Bluetooth SDP service record: NSInternalInconsistencyException - Invalid parameter not satisfying: serviceData != nil`. PyObjC IOBluetooth 11.1 foi instalado para o Python 3.9; o erro persistiu. Portanto, CP-2 continua **não aprovado**: testar pareamento, 20 ciclos conectar/desconectar, falhas e recuperação com adaptador ELM327 Bluetooth Classic conhecido; depois testar no veículo estacionado. O emulador TCP confirma parser, transporte debug e UI, não rádio Bluetooth, compatibilidade do clone genérico ou dados de ECU real.
