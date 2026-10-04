# Mapeamento atual — Driving Companion

Atualizado em 2026-10-01: Home responsiva, BOOST suplementar, monitoramento (0.1.7/0.1.8) e reconexão limitada (0.1.9). Evidências e instalação atual ficam em `IMPLEMENTATION_PROGRESS.md`; seções datadas anteriores são históricas.

## Visão do sistema

```text
telemetria simulada ─┬─> Home (vibe, shift lights, instrumentos)
                     ├─> Música (fila e player simulado)
                     ├─> Navegação (rota/provedor fictícios)
                     └─> Performance (cluster SVG + métricas)

perfil/permissões ───> Configurações
OBD/PIDs/DTCs ───────> Diagnóstico
```

O preview em `web-preview/` concentra a demonstração interativa. O Android em `android-app/` usa Kotlin/Compose, estado/reducer e gateways de plataforma; implementa conexão Classic OBD no build real e simulador TCP restrito ao build debug. Ainda não reproduz todas as telas do preview.

## Componentes e estado do preview web (não do Android)

| Área | Implementado hoje | Fonte de dados | Limite atual |
| --- | --- | --- | --- |
| Home | Vibe Eco/Cruise/Sport/Attack, player, espectro e 3 instrumentos | `liveTelemetry` simulada | Sem rádio, áudio ou OBD real |
| Música | Metadados, fila de 5 faixas e controles | estado local + Web Audio | Sem Spotify/MediaSession real |
| Navegação | Rota, mapa, ETA, busca e provedor alternável | estado fictício | Sem GPS, Maps/Waze ou deep link real |
| Performance | Cluster SVG de 5 instrumentos, shift lights, métricas e aceleração | telemetria simulada | Sem sensores, giroscópio ou calibração por veículo |
| Configurações | Perfil persistido, unidade, dispositivo e permissões simulados | `localStorage` | Sem integração real no preview web |
| Diagnóstico | Scan, DTC/PIDs e manutenção simulados | fixtures locais | Sem ECU, histórico ou persistência real no preview web |

## Fluxo de execução do preview

1. `index.html` carrega a estrutura das telas.
2. `styles.css` e `performance-layout.css` definem o design responsivo e o cluster.
3. `app.js` mantém navegação, fixtures, `liveTelemetry`, persistência e ações.
4. `advanceDemo()` altera a telemetria; a UI recalcula gauges, vibe, shift lights e instrumentos.
5. `localStorage` preserva apenas perfil, conexão simulada e permissões.

## Fluxo Android

### Apresentação nativa (não confundir com as fixtures web acima)

- Cinco destinos primários: Home, Música, Navegação, Performance e Mais. Configurações/Saúde/Economia/Diagnóstico ficam em Mais; Diagnóstico é destino secundário sem alterar as cinco abas primárias.
- `PerformanceState` transforma amostras qualificadas em leituras/estados explícitos. Ausência, dado antigo ou PID não suportado não recebem números/ponteiros; zero medido permanece zero.
- `TelemetryRenderTime` usa o relógio monotônico atual depois de obter o snapshot; o timer de 500 ms apenas invalida a UI para envelhecimento. Um tick anterior à amostra não pode classificá-la falsamente como futura. Amostras realmente futuras e antigas continuam rejeitadas, com quatro testes de regressão.
- `ClusterLayout` representa Central/5 círculos e seus IDs persistidos. `ClusterSizing` dimensiona o conjunto completo antes de posicionar instrumentos, sem scroll e com até 4 dp de intervalo. Retrato adapta cada composição; paisagem preserva RPM central dominante.
- `DialSizing` calcula fonte numérica por diâmetro, quantidade de caracteres e escala de fonte. `PerformanceDashboard` desenha gauges em Canvas, não usa imagens das referências.
- A escolha do layout fica em SharedPreferences privadas `display_preferences/cluster_layout`. Isso não constitui histórico de sessões/telemetria.
- Home/Música usam FFT digital experimental e estados reais de captura. Metadados/controles permanecem indisponíveis, sem fingir integração Spotify. Abertura do Spotify e deep links externos Maps/Waze são implementados; não há mapa/GPS embutido.

### Incremento de telas — 0.1.7/0.1.8

- `HomeSizing` reserva altura dos três manômetros antes de distribuir o restante ao espectro. Paisagem usa espectro em largura total e rodapé com player/instrumentos; retrato mantém player e instrumentos abaixo. A ação de sessão fica no rodapé da Home horizontal, evitando uma faixa extra. O espectro não liga automaticamente.
- `GaugeScale` aceita BOOST negativo (-1 a 2 bar na escala visual provisória); valor ausente/não finito não desenha agulha. `HomeSizing.readoutTypography` adapta fonte a diâmetro/caracteres/fontScale; hub usa 56% do diâmetro. A 0.1.7 cortava o último dígito do BOOST negativo em retrato; a 0.1.8 corrige isso, confirmado por PNG no POCO.
- `BoostInset` coloca manômetro/agulha/número sincronizados dentro do RPM nos dois modelos e orientações. É instrumento suplementar, não sexto cluster primário. Os cinco instrumentos e seleção persistida permanecem; inset tem semântica acessível própria.
- `MonitoringScreens` implementa Saúde/Economia em Mais com leituras qualificadas, cobertura e ações. `MonitoringCoverage` conta somente valores finitos disponíveis, incluindo zero. Cobertura não é score de saúde; Economia não calcula consumo/autonomia/eficiência. Paisagem tem cobertura/ações e detalhes em duas colunas; rolagem vertical é permitida nestas telas.
- Navegação confirma destino/provedor antes de abrir app externo. Resultado comunica envio/indisponibilidade, não rota/ETA inventado. Música tem captura digital e abertura do Spotify, sem controles/metadados reais até integração autorizada. Não há nova permissão, SDK ou persistência de telemetria neste incremento.

`MainActivity` → `AppScreen` → `HomeState`/`DrivingSession` → `AndroidObdConnectionController` → gateway Bluetooth Classic (`real`) ou gateway TCP loopback (`debug`). O controller gerencia conexão, descoberta de PID, telemetria e polling; trabalho Bluetooth é vinculado ao serviço foreground OBD, enquanto o simulador debug encerra no `Activity.onStop`.

### Aquisição OBD e contratos

- `ObdPollingSchedule` agenda apenas sinais cujos PIDs estejam `SUPPORTED` no `Mode01Catalog`. Sinais desconhecidos ou não suportados não são consultados como se fossem válidos.
- Intervalos provisórios: MAP, RPM, velocidade e tensão do módulo (`PID 0142`, não estado de carga) a cada 1.000 ms; pressão barométrica, temperaturas de óleo/arrefecimento/ambiente e combustível a cada 2.500 ms. Falha por PID duplica o intervalo até 15.000 ms; sucesso restaura a base.
- `ObdTelemetrySampler.readScheduled` atualiza sinais vencidos e devolve o cache dos demais sem alterar seus timestamps. Dados ausentes/inválidos tornam-se `Unavailable`, nunca zero inventado. BOOST é MAP menos pressão barométrica dividido por 100, e seu timestamp é o mais antigo dos dois insumos.
- O controller cria scheduler e sampler por conexão, descobre páginas Mode 01 e lê em ciclos guiados por `millisecondsUntilNext`, usando relógio monotônico Android. Para catálogo vazio, tenta nova descoberta após 2.500 ms, sem tratar ausência de ECU como queda de transporte.
- Na 0.1.9, `ObdConnectionLoop` une conexão/polling no mesmo job. Timeout/IOException fecha cliente antigo, limpa scanner/telemetria e mantém `CONNECTING` ao aguardar 500/1.000/2.000/4.000 ms, até cinco tentativas totais. Amostras bem-sucedidas não reiniciam o orçamento; esgotar exige nova ação do usuário. Cada novo cliente refaz handshake, catálogo, sampler e scheduler.
- `ObdConnectResult.Failed` tem categoria explícita, permanente por padrão. Permissão negada, Bluetooth desligado/indisponível, despareamento, transporte incompatível ou erro desconhecido/protocolo inválido não têm retry. Não muda dispositivo/transporte automaticamente. Enumeração cancela conexão se encontra Bluetooth desligado/indisponível/permissão negada.
- `disconnect`, fim de sessão, destruição do serviço e `onStop` do simulador cancelam o mesmo job; socket devolvido tardiamente é fechado. Guardas de identidade/atividade impedem publicação de trabalho substituído. Serviço não exportado conserva notificação durante `CONNECTING`; não reinicia após encerramento manual ou morte do processo.
- A política de polling permanece provisória: o teste histórico de 20 ticks virtuais confirmou 20 consultas MAP/tensão, 7 barométricas e zero de óleo, mas não mede frequência física, latência de ECU, carga ou adequação a veículo.

### Diagnóstico OBD genérico (0.1.5)

- `AndroidObdConnectionController` possui um único `ObdDiagnosticScanner` ligado ao ciclo de vida da conexão; a tela secundária Diagnóstico é alcançada por Mais. O scanner executa somente após “Executar consulta”, apenas com conexão ativa no build real, rejeita uma segunda execução simultânea e mantém o relatório apenas em memória.
- Uma consulta faz, em ordem, `0101` (MIL/contagem reportada), `ATDPN` (protocolo) e `03` (DTCs de emissões confirmados). Não consulta todos os módulos nem códigos pending/permanent, readiness ou diagnósticos mecânicos; não envia `04` nem comandos arbitrários. A contagem de `0101` não é apresentada como lista de códigos. A ausência de DTC confirmado não declara o veículo saudável.
- Parser limita cada resposta a 4096 caracteres, aceita somente protocolos reconhecidos/formatos completos e valida payload, tamanho, padding e sequência ISO-TP conforme protocolo; resposta desconhecida, truncada ou inválida resulta em `Unsupported`/`Invalid`. `NO DATA` é indisponível (`NO_SAMPLE`), distinto de resposta válida completa sem DTC (`Available(emptyList())`). [ELM327 datasheet, pp. 36–37](https://elmelectronics.com/wp-content/uploads/2020/05/ELM327DSL.pdf), para interpretação de MIL/DTCs e diferença do payload CAN.
- O relatório registra tempo monotônico (`observedAtElapsedRealtimeMs`) e época (`observedAtEpochMs`) e identifica origem simulada ou resposta do adaptador na UI. Estado não é persistido. Timeout total de 30 s; cancelamento e limpeza de resultado ao desconectar ou falhar. Cada comando usa o mutex de transporte compartilhado com polling, sem exclusividade do scanner sobre o transporte.
- A UI exibe somente leitura e limites explícitos, diferencia indisponível/erro de lista vazia, e não infere saúde do veículo. Não há novas permissões nem dependências para esse caminho. O simulador debug usa integração auxiliar na porta 35002; a porta principal 35000 permanece reservada ao teste físico/aparelho e não deve receber host test.
- Na 0.1.5, real 89/90 casos passaram (1 skip da porta 35000), demo 89/89; build/lint e realRelease passaram. SHA-256 local/instalado idêntico: `9517f5893b10de2dc54b9179dfae56c7e772c5847c34fc7870ead60d357e3626`. O POCO retornou MIL apagada, contagem 0 e nenhum DTC confirmado, com origem simulada e horário. Desconectar removeu o relatório e desabilitou a consulta; PNG/XML em `evidence/2026-10-01/poco-diagnostics-v015*` e `poco-diagnostics-disconnected-v015*`. Isso não valida diagnóstico físico ou códigos não vazios em hardware.

### Interpolação visual dos instrumentos (0.1.6)

- `InstrumentMotion` atua somente na apresentação. Cada instrumento de Home/Performance usa `animateFloatAsState` com mola amortecida (`dampingRatio=1`, `stiffness=220`, threshold `0.01`), preservando posição/velocidade ao redirecionar para uma nova amostra. Agulha/arco e numeral compartilham o mesmo valor interpolado; somente o texto é arredondado. Referência: [animações por valor do Compose](https://developer.android.com/develop/ui/compose/animation/value-based).
- A animação fica nas folhas de UI, não no estado global; não altera o polling, timestamps, relatórios ou cálculos. Ausência/invalidez/idade removem imediatamente o valor e o grupo de animação. A primeira amostra válida após ausência aparece na posição real, sem varrer valores fictícios. Zero válido anima normalmente; BOOST negativo é preservado. Inércia visual não pode mostrar RPM/velocidade/combustível negativos ou combustível acima de 100%.
- A semântica acessível informa o alvo qualificado, não cada fração animada, evitando readouts de tela frame a frame. Os numerais visuais interpolam; XML acessível não prova a fluidez. As APIs nativas de animação são utilizadas sem modificar a escala de animação do sistema. Modo de movimento reduzido ainda requer validação específica.
- Build/lint real/demo e realRelease passaram; testes atuais real 98 casos/97 passados/1 skip e demo 97/97, zero falhas/erros. Oito testes `InstrumentMotionTest` cobrem frames intermediários a cada 16 ms, settling, redirecionamento, zero, ausência/invalidez, precisão/localidade, BOOST negativo e separação do domínio. São testes JVM de política/matemática, não evidência de FPS ou de todos os aparelhos. Ver registro versionado em `evidence/2026-10-01/DIAGNOSTICS_AND_MOTION_VALIDATION.md`.
- A 0.1.6 está instalada com SHA-256 local/instalado igual. Quatro PNG/XML no POCO confirmam os dois modelos nas duas orientações sem scroll e com numerais/escalas contidos. Vídeo silencioso confirma posições/valores intermediários de RPM/velocidade. Métricas modernas/legadas de gfxinfo são mistas; não fecham o gate de frame pacing ou o orçamento de recursos.

## Evidência executada

- Em 2026-10-01, evidência histórica da 0.1.4: quatro layouts/orientações no POCO, incluindo cinco instrumentos/bounds/sem scroll e inspeção visual dos números/marcações/BOOST; troca, rotação e preferência após force-stop/cold start observadas. Dez inspeções ao vivo, incluindo RPM zero, não exibiram leitura inválida/antiga. Isso não comprova monitoramento contínuo ou ECU física. Ver `evidence/2026-10-01/VALIDATION_SUMMARY.md`.

- Preview aberto em `http://localhost:4173/` e navegadas as telas Home, Música, Navegação, Performance, Mais, Configurações e Diagnóstico.
- `./gradlew test assembleDebug lintDebug`: compilação, testes unitários, APK debug e lint concluídos com sucesso.
- Evidência de 2026-09-30 às 17:54 para aquisição: `realDebug` tests/build, `demoDebug` tests, `realRelease` build e `lintRealDebug` passaram. XML registra real 50/51 (1 skip) e demo 49/50 (1 skip, engineoff sem porta). O caso adaptativo usa tempo virtual; esses resultados não validam timing em hardware.
- `node e2e-check.mjs`: não executou neste ambiente porque o script depende de iniciar o binário `/Applications/Google Chrome.app/...` em uma porta CDP; a validação equivalente foi feita no browser do Codex, mas o teste automatizado precisa de ajuste de ambiente.
