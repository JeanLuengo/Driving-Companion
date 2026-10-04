---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Providers e estados de domínio

## Papel

“Provider” é um nome de fronteira lógica: fornece estado consumível, esconde sua origem e torna ausência/qualidade explícita. Não define automaticamente classe, singleton, ViewModel ou biblioteca de fluxo.

## Catálogo de providers lógicos

| Provider | Responsabilidade | Entradas permitidas | Saída | Não responsabilidade |
| --- | --- | --- | --- | --- |
| Session | capacidade e ciclo da experiência | rádio, permissões, capacidades | estado da sessão | interpretar veículo |
| Obd | aquisição e conexão OBD | transporte e consulta | leituras qualificadas | Health/tema |
| Metrics | nomear e normalizar métricas | leituras OBD | métricas qualificadas | inventar fallback |
| Media/Audio | estado de mídia e espectro disponível | plataforma/player | metadados, ações e bandas | intensidade do carro |
| Driver Intent | intenção momentânea | somente sinais de exigência definidos no futuro | estado de intenção | óleo/coolant/Health |
| Health | condição e significado | métricas de saúde/contexto | score/insights futuros | tema de intenção |
| Theme | aparência derivada | intenção e áudio conforme UX | tokens visuais | consulta a PIDs |
| Diagnostics | demanda e apresentação de investigação | intenção de usuário + estados | estado de investigação | comandar transporte diretamente |
| History | consulta a histórico e ocorrências | registros persistidos | timeline/registros | definir política de retenção |
| Navigation | disponibilidade e abertura de navegação | intenção de usuário + plataforma | estado/resultado | desenhar mapa próprio |
| Notification | entrega de alertas autorizados | ocorrência qualificada | resultado de entrega | escolher severidade |

## Separação obrigatória

Driver Intent não aceita temperatura de óleo nem coolant. Audio entrega espectro sem receber telemetria para alterar amplitude. Theme recebe estado já derivado, não o adaptador. Health e Notification não têm autoridade para decidir que uma mensagem pessoal será mostrada na Home.

## Mecanismo de estado

Kotlin/Compose está decidido; o uso de `StateFlow`, `SharedFlow`, callbacks ou outra composição ainda é proposta de implementação. Para qualquer opção, o contrato deve garantir:

- leitura do estado atual;
- indicação de indisponibilidade, idade e erro;
- cancelamento ao encerrar a sessão;
- testes sem Bluetooth, player ou carro;
- ausência de polling pela UI.

## Contrato de qualidade

Cada provider que expõe dado derivado deve preservar ou explicar sua qualidade. Por exemplo, um Health Score futuro não pode parecer definitivo se as métricas necessárias estiverem ausentes. A taxonomia de qualidade fica em OPEN-008.

## Referências

[Arquitetura](Architecture.md) · [Repository](Repository.md) · [OPEN-001](../../TODO_ARCHITECTURE.md) · [OPEN-009](../../TODO_ARCHITECTURE.md)
