# Incremento Android — diagnóstico e instrumentos suaves

Data: 2026-10-01, America/Sao_Paulo. Escopo: protocolo simulado no POCO X7 Pro, Android 16, e UI nativa. Não valida veículo, OBD Bluetooth físico, iOS, isolamento Spotify ou produto completo.

## 0.1.5 — diagnóstico somente leitura

- `realDebug` versionCode 6 instalado e aberto (COLD, Status ok). SHA-256 local/instalado: `9517f5893b10de2dc54b9179dfae56c7e772c5847c34fc7870ead60d357e3626`.
- Build real/demo debug, realRelease, testes real/demo e lint real/demo passaram. Real 90 casos: 89 passaram/1 skip; demo 89/89. O skip reserva a porta 35000 ao aparelho; cinco integrações por variante usam auxiliares 35002/35001.
- Consulta enviada somente após ação explícita: `0101`, `ATDPN`, `03`. O cenário car retornou `41010007A100`, `A6`, `4300`. UI mostrou MIL apagada, contagem 0, nenhum DTC confirmado, origem SIMULADOR e hora da consulta. PNG/XML `poco-diagnostics-v015` inspecionados. [ELM327 datasheet, pp. 36–37](https://elmelectronics.com/wp-content/uploads/2020/05/ELM327DSL.pdf): interpretação de MIL/DTCs e diferença do payload CAN. Modo 04 não é implementado.
- Após “Desconectar simulador”, `poco-diagnostics-disconnected-v015.xml` contém Scanner OBD-II/sem conexão, botão Executar consulta desabilitado e nenhum relatório/origem anterior. PNG correspondente preservado.
- Tentativas anteriores de navegação foram recusadas pelos guards, sem conectar adaptador físico; capturas `poco-diagnostics-route-failed-v015` são da rota falha, não da consulta bem-sucedida. O helper foi corrigido: aba Mais selecionada numa tela secundária não equivale ao hub; retorno usa BackHandler em tela reconhecida, com verificação de foreground e heading.
- Parser e leitor têm testes de protocolos estritos, famílias de DTC, contagens/padding, quadros completos/sequência ISO-TP, respostas ambíguas/incompletas, limite 4096, NO DATA versus lista vazia, clocks e cancelamento. Scanner testa consulta única, limpeza, cancelamento e ausência de publicação antiga após nova consulta. Não há diagnóstico mecânico, todos os módulos, códigos pending/permanent ou readiness.

## 0.1.6 — suavização de apresentação

- `realDebug` versionCode 7 instalado e aberto (COLD, Status ok); `dumpsys package` confirmou 0.1.6. SHA-256 local **e instalado**: `a440e701c46c1dd1b991a4cd02c35c6436c8a5825e3ec869c87c70a82769f05e`, após resolver o novo `base.apk` com `pm path`.
- Build real/demo debug, realRelease e lint real/demo passaram; teste final após ampliar BOOST negativo/frames intermediários: real 98 casos, 97 passaram/1 skip, demo 97/97, zero falhas/erros.
- Oito testes de `InstrumentMotion` usam a mesma mola da UI: estado inicial exato, frames estritamente intermediários e amostragem a cada 16 ms, monotonicidade/sem ultrapassar o alvo para transição partindo de repouso, settling, posição/velocidade no retarget, zero, ausência/invalidez, float fora de faixa, precisão pt-BR, BOOST negativo, limites visuais e imutabilidade do dado de entrada. Não são teste de FPS, recomposição ou E2E Compose.
- `animateFloatAsState` está nas folhas dos instrumentos: agulha/arco e número usam um valor comum. A apresentação interpolada não é reinserida em telemetria, diagnósticos ou cálculos. Ausência/invalidez/idade removem o valor de imediato; recuperação parte da primeira amostra válida. [Referência Compose](https://developer.android.com/develop/ui/compose/animation/value-based).
- A semântica acessível informa a última amostra qualificada, não cada frame visual. Isso reduz atualizações de readout e permite controle guardado sem usar números interpolados como prova de telemetria. XML e screenshots isolados não comprovam fluidez.
- `aapt dump permissions` confirmou ausência de INTERNET em realRelease. Nenhuma nova permissão, SDK, componente exportado, persistência ou captura de áudio foi adicionada por diagnóstico/suavização.

### Verificação de movimento no POCO

- Os quatro conjuntos PNG/XML `poco-central-landscape-animated-v016`, `poco-central-portrait-animated-v016`, `poco-five-landscape-animated-v016` e `poco-five-portrait-animated-v016` passam: cinco instrumentos dentro do painel, bounds quadrados, nenhum scroll. Os quatro PNGs foram inspecionados: numerais, unidades e escalas cabem. Troca de layout/rotação manteve o simulador; o app foi deixado em 5 círculos/paisagem. A escala de animação do sistema foi somente consultada e retornou 1.0; não foi alterada.
- `poco-motion-v016.mp4`: captura de tela sem áudio, 1280×576, duração 11,9655 s. O stream contém vídeo e metadados, não áudio. A taxa codificada média ≈118,6 fps é do screenrecord/compositor, não medição independente de FPS do app.
- Filmstrip `poco-motion-first-2s-v016.png` extrai vinte frames a cada 100 ms. Inspeção mostra, por exemplo, RPM 4062 → 3355 → 2189 → 1597 → 1391 → 1326 → 1310 → 1305 → 1304; depois 1304 → 1088 → 459 → 152 → 45 → 13. Velocidade acompanha posições intermediárias (68 → 70 → 82 → 89 → 91 → 92; depois 92 → 89 → 57 → 39 → 32). Ponteiros percorrem posições intermediárias, sem salto direto entre os alvos nesses eventos observados. Isso não é garantia de todos os eventos, aparelhos ou cargas.
- `poco-motion-gfx-v016.txt`, após reset **apenas dos contadores gráficos do app**: 2978 frames contados, jank moderno 0%, missed-vsync/deadline 0, p50 10 ms/p95 19 ms/p99 20 ms; jank legado 60,91% e contador high-input-latency 5956. Os critérios/counters modernos e legados diferem; não declarar desempenho perfeito/120 fps ou fechar CP-9 a partir disso. Captura concorrente pode influenciar o resultado. Perfil dedicado sem screenrecord, múltiplos aparelhos e movimento reduzido continuam pendentes.

## Infraestrutura e limites

- O mesmo emulador principal PID 9895 continua em 127.0.0.1:35000; conexão estabelecida pelo ADB foi confirmada após instalar/conectar 0.1.6. Auxiliares PID 22911/22912 em 35002/35001 permanecem separados. Nenhum reinício do principal, cenário alterado ou conexão ao OBDII físico.
- Critérios amplos CP-2/CP-3/CP-5 permanecem abertos: Bluetooth/ECU física, diagnóstico completo, longa duração, múltiplos dispositivos, fonte ampliada, movimento reduzido e distração. Evidência histórica 0.1.4 de quatro layouts/orientações permanece em `VALIDATION_SUMMARY.md`.
