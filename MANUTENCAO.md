# Manutenção e operação

## Desenvolvimento após 0.1.9

O Gradle da base declara 0.1.10-prototype (11). A instalação 0.1.9 no POCO é uma evidência histórica separada. Para reproduzir os checks, consulte [Android](android-app/README.md), [Swift](ios-app/README.md) e [workflow](.github/workflows/native.yml).

- Android consulta apenas a lista fechada do cliente ELM após o handshake. Novos PIDs exigem atualização da lista e teste. A descoberta agendada retenta páginas ausentes depois de pelo menos 2,5 / 5 / 10 / 15 s, com nova tentativa na próxima oportunidade do polling e teto provisório de 15 s para a espera programada. Recomeça o intervalo ao avançar de página e abandona o cache ao substituir a conexão. Política provisória de bancada.
- Simulador Android identifica origem direta e derivada por amostra. Uma leitura vencida perde o valor visível. Logs e ensaios de CI não coletam telemetria física.
- O job Android usa o wrapper validado, executa o script de verificação, verifica a ausência de INTERNET no APK realRelease e roda a classe de integração TCP separadamente em realDebug. As contagens por variante anteriores à rodada TCP incluem skips opt-in. O gateway reservado à porta 35000 continua fora da CI.
- O job preview usa o servidor em loopback e Chrome headless. A cobertura do script atual é o painel Performance simulado. Ao rodar localmente, use um checkout descartável para não sobrescrever a captura versionada `web-preview/performance-final.png`.

## Histórico — 0.1.9

Estado de instalação/evidências: `IMPLEMENTATION_PROGRESS.md`. Registros 0.1.4–0.1.6 abaixo são históricos, não descrevem a versão corrente.

- Home horizontal tem espectro em largura total e player/três manômetros com altura reservada. BOOST suplementar dentro de RPM não deve desaparecer ao trocar Central/5 círculos ou rotacionar.
- Saúde/Economia em Mais mostram dados qualificados/origem. Cobertura não equivale a saúde; não há fórmula aprovada de consumo/eficiência. Música depende da integração de metadados/controles; espectro não isola Spotify dos outros apps.
- Reconexão limitada ao mesmo conector escolhido pelo usuário: cinco tentativas totais por ativação, com 500/1.000/2.000/4.000 ms. Só timeout/IOException recuperam automaticamente. Sucesso não zera o orçamento; falha terminal exige nova ação. A espera mostra `CONNECTING`, sem reutilizar leituras anteriores.
- Desconectar/Encerrar cancela espera/polling e fecha cliente; conexão não deve reaparecer por essa ação. Permissão negada, Bluetooth desligado/despareamento/protocolo incompatível exigem ação do usuário. Não altere permissões/pareamento para esconder estas condições.
- Simulador debug ainda encerra no `Activity.onStop`, exceto rotação; isso não é queda a recuperar. Bluetooth real pertence ao serviço foreground. Não inferir recuperação física, 60 minutos de estabilidade ou tolerância a kills OEM de testes TCP/JVM.
- `android-home-evidence.sh`/`android-cluster-evidence.sh` precisam de tags inéditas e inspeção PNG para glifos além de bounds. `android-screen-evidence.sh <tag> <heading>` registra outras telas. Dumps/controles sempre seriais; verifique mesma porta/processo antes de reiniciar qualquer simulador silencioso.
- `ObdConnectionLoopTest` usa espera injetada/clientes falsos. O teste opt-in de reconexão fecha apenas seu socket na porta auxiliar, refaz handshake e recupera amostra; não encerra emulador ou remove reverse. Nunca use 35000 para esse caso.

## Iniciar o preview

```bash
cd outputs/DrivingCompanion/web-preview
python3 -m http.server 4173
```

Abra `http://localhost:4173/`. O preview não depende de backend.

## Validar Android

```bash
cd outputs/DrivingCompanion
./scripts/verify-android.sh
```

O script usa `JAVA_HOME` apontando para um JDK 17 ou detecta o `openjdk@17` do Homebrew neste Mac. Android SDK continua necessário via `android-app/local.properties` ou variável de ambiente compatível. O mesmo comando em outra máquina ainda precisa ser executado antes de fechar CP-0. `test` executa os testes unitários das variantes. Os APKs debug são:

- Demo: `app/build/outputs/apk/demo/debug/app-demo-debug.apk`
- Real (experimental): `app/build/outputs/apk/real/debug/app-real-debug.apk`

A variante `real` é experimental; compilação e lint não comprovam as integrações. Em 2026-10-01 foi instalado via ADB `0.1.4-prototype` (versionCode 5), com SHA-256 instalado/local idêntico. Performance oferece **Layout: Central / Layout: 5 círculos**; o seletor alterna os modelos e salva a escolha. Os dois modelos nas duas orientações passaram no POCO nas verificações de cinco instrumentos/bounds/sem scroll e inspeção visual dos números/marcações/BOOST. Troca, rotação e preferência após force-stop/cold start também foram verificadas. Ao fim, Performance estava em 5 círculos/paisagem, com o simulador conectado. Isso não valida Bluetooth/veículo, outros dispositivos ou o ciclo de áudio nesta versão.

Validação histórica 0.1.6: real/demo build/lint/unit e realRelease passaram; XML real 98 casos (97 passaram, 1 skip), demo 97 (todos passaram), sem falhas/erros. O skip reserva o gateway 35000 ao aparelho. `evidence/2026-10-01/DIAGNOSTICS_AND_MOTION_VALIDATION.md` registra 0.1.5/0.1.6; para o incremento atual use `UI_AND_RECONNECTION_VALIDATION.md` no mesmo diretório.

### Diagnóstico genérico sob demanda — 0.1.5

O scanner secundário fica em Mais → Diagnóstico, sem alterar as cinco abas primárias. Na variante real, “Executar consulta” inicia uma única consulta somente leitura quando OBD está ativo. O estado e o relatório existem apenas em memória e são limpos/cancelados ao desconectar ou falhar; cada requisição compartilha o mutex de transporte com os comandos de polling. O limite total é 30 s.

A consulta envia somente `0101`, `ATDPN` e `03`, nesta ordem: estado MIL/contagem informada e DTCs de emissões confirmados. Não cobre todos os módulos, códigos pending/permanent, readiness ou diagnóstico mecânico; não envia `04`, não apaga códigos e não permite comandos arbitrários. UI não deve declarar o veículo saudável por MIL apagada ou lista vazia. Timestamp monotônico e de época e proveniência simulador/adaptador acompanham o relatório.

Respostas têm limite de 4096 caracteres e parsing estrito de protocolo e payload completo. Formato/protocolo desconhecido ou resposta incompleta/inválida é `Unsupported`/`Invalid`; `NO DATA` é indisponível, não lista vazia. Somente resposta completa válida sem DTC pode resultar em lista vazia. Referência: datasheet ELM327, pp. 36–37. A integração de simulador usa a porta auxiliar 35002. Preserve 35000 para o aparelho/host físico: não execute host test nela.

Validação 0.1.5: tarefas de build/unit/lint acima passaram; real 89/90, 1 skip da porta reservada; demo 89/89. APK versionCode 6, SHA-256 local e instalado `9517f5893b10de2dc54b9179dfae56c7e772c5847c34fc7870ead60d357e3626`. O POCO confirmou a consulta do cenário car (MIL apagada, contagem 0, nenhum DTC confirmado) e sua limpeza/botão desabilitado ao desconectar. Capturas versionadas constam no novo registro. Não extrapolar para ECU física ou para códigos não vazios em hardware.

### Instrumentos suaves — 0.1.6

`InstrumentMotion` interpola agulhas/arcos e números nas folhas de Home/Performance com mola amortecida, sem mudar amostras, polling ou timestamps. Uma nova amostra redireciona o movimento atual. Sinal ausente, inválido ou antigo fica sem agulha/número imediatamente; a primeira leitura após recuperar o sinal não inventa uma varredura desde zero. Semântica acessível informa a amostra qualificada, por isso o XML pode mostrar o alvo antes do número visível: use vídeo, não apenas UIAutomator, para avaliar a transição.

Para troubleshooting: confira a versão instalada (`dumpsys package`), a conexão simulada e a escala de animação via consulta somente leitura (`settings get global animator_duration_scale`). Não sobrescreva preferências de acessibilidade do usuário para forçar animações. Registre vídeo sem áudio com app em primeiro plano e preserve o simulador principal/ADB reverse. Oito testes JVM cobrem política/curva; validações de movimento reduzido, frame pacing em outros aparelhos e uso prolongado continuam abertas.

## Aquisição OBD adaptativa

`ObdPollingSchedule` define intervalos base provisórios: MAP, RPM, velocidade e tensão do módulo a cada 1 s; pressão barométrica, temperaturas do óleo/arrefecimento/ambiente e combustível a cada 2,5 s. Falhas aumentam o intervalo daquele PID por duplicação até 15 s; sucesso restaura a base. `ObdTelemetrySampler.readScheduled` consulta apenas PIDs suportados, mantém timestamps em cache e deriva BOOST usando o timestamp mais antigo entre MAP e pressão barométrica. O controller descobre PIDs e aguarda o prazo calculado entre ciclos. Esses intervalos não foram aprovados para veículo.

Em 2026-09-30 às 17:54, Gradle confirmou `realDebug` tests/build, `demoDebug` tests, `realRelease` build e `lintRealDebug`. XML: real 50 passados/1 pulado em 51; demo 49 passados/1 pulado em 50 (engineoff sem porta). O teste simulado de 20 ticks virtuais consultou MAP e tensão 20 vezes, barométrica 7 vezes e óleo zero vezes. Ticks virtuais não medem frequência física ou latência de veículo. Diagnóstico genérico somente MIL e DTC de emissões confirmados está implementado parcialmente em 0.1.5; cobertura de todos os módulos, códigos pending/permanent, readiness e diagnóstico mecânico não faz parte do escopo. Reconexão e validação com ECU física continuam sem comprovação. Não rode builds somente para atualizar este registro; use o roteiro em `OBD_EMULATOR_VALIDATION.md` quando for executar uma nova validação.

### Terminal persistente ao restaurar processo de teste

Uma restauração anterior por pipe terminou por EOF, interrompendo o processo; o terminal PTY manteve o processo ativo durante os testes. Para tarefas longas, inicie o emulador/teste em uma sessão de terminal PTY persistente e acompanhe a mesma sessão, em vez de depender de pipe/EOF. Verifique o processo e a porta antes de iniciar outra instância para evitar concorrência ou consultas sem resposta. O estado do processo não persiste entre sessões do Codex: confirme-o novamente ao retomar.

## Troubleshooting conhecido

- O E2E usa Chrome headless e CDP na porta 9331. Se Chrome não iniciar, validar o caminho do binário e executar com um Chrome instalado compatível.
- O preview usa dados simulados por desenho. Uma tela “conectado” não comprova Bluetooth, OBD, GPS ou Spotify reais.
- Estado inesperado após reload: limpar somente os dados do site `localhost:4173` ou remover as chaves `dc-profile`, `dc-device-connected` e `dc-permissions` no armazenamento local.
- As variantes demo e real possuem build/lint e testes locais atuais. USB no POCO exercitou aquisição simulada; o transporte Bluetooth e a aquisição em ECU física não foram validados.
- Se `adb devices -l` estiver vazio, conferir cabo de dados e conexão física; não presumir permissão negada nem reiniciar o emulador. Após reconectar, conferir/restabelecer somente `adb reverse tcp:35000 tcp:35000` e conectar o simulador em Mais → Config. Preserve a porta principal para o POCO e não tente o OBDII físico.
- “Leitura inválida” transitória em 0.1.3 podia resultar do último tick da UI anterior à amostra, não de payload inválido. A 0.1.4 usa `TelemetryRenderTime` com relógio monotônico atual e mantém a rejeição de dados realmente futuros/antigos. Os quatro testes de regressão passam; dez inspeções no POCO não exibiram esse aviso nem leitura antiga, incluindo RPM zero válido. É uma observação limitada, não garantia de ausência de erros; não afrouxar o parser para ocultar falhas reais.
- Para conferir os clusters, executar `scripts/android-cluster-evidence.sh` com uma tag nova após cada troca/orientação. O script verifica cinco instrumentos, bounds e ausência de scroll, mas a imagem ainda precisa de inspeção visual para sobreposição de glifos/overlays. Não executar dumps UIAutomator simultâneos.

## Critério de pronto para cada integração

Registrar aparelho/versão, hardware usado, logs sem dados sensíveis, teste reproduzível, comportamento de falha e atualização do roadmap antes de marcar uma integração como concluída.

O sequenciamento completo, os gates e a matriz de validação estão em `REAL_IMPLEMENTATION_PLAN.md`.
