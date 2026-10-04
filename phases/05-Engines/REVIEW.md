# Revisão da Fase 5 — Engines

Data: 2026-09-08. Resultado: sete documentos redigidos e revisão de consistência concluída. A fase define responsabilidades, contratos e ensaios de domínio; não implementa algoritmo, calcula score, notifica usuário, controla player ou integra aplicativo de navegação.

## Entregas

| Documento | Pergunta respondida |
| --- | --- |
| [DriverIntentEngine](DriverIntentEngine.md) | O que Intent significa e o que não pode entrar nele? |
| [HealthEngine](HealthEngine.md) | Como traduzir condição sem prometer diagnóstico? |
| [AudioEngine](AudioEngine.md) | Como preservar a semântica musical e degradar mídia? |
| [ThemeEngine](ThemeEngine.md) | Como a intensidade governa aparência, não telemetria/áudio? |
| [RuleEngine](RuleEngine.md) | Como eventos candidatos mantêm evidência e separação de efeitos? |
| [DriverCoach](DriverCoach.md) | Como orientar sem distrair ou julgar? |
| [ExternalActions](ExternalActions.md) | Como tratar navegação/notificação como capacidades condicionais? |

## Invariantes confirmados

- Óleo e coolant não entram em Driver Intent (DEC-021).
- Health não controla Theme/Intent; alertas têm entrega separada.
- Áudio controla altura das barras; Intent controla aparência em gradiente (DEC-015–018).
- UI recebe estados e intenções, não chamadas diretas a OBD, player, notificações ou navegação.
- Dados ausentes/obsoletos não recebem interpretação confiante.
- Notificação e persistência são efeitos posteriores a evento candidato, com políticas ainda abertas.

## Pendências preservadas

OPEN-005 (mídia), OPEN-008–012 (qualidade, Intent, economia, Health, Coach/alertas), OPEN-016 (navegação), OPEN-017 (design) e OPEN-019 (eventual compartilhamento/IA) continuam abertos. Nenhuma escala, limiar, entrada de algoritmo, subscore, mensagem, provedor, biblioteca ou política de entrega foi aprovada.

## Verificação documental

- Os sete documentos do escopo existem e estão vinculados no README.
- Cada engine define entrada, saída, limites e casos de teste.
- DEC-003, DEC-007–019 e DEC-021–026 permanecem coerentes.
- Os limites OBD de capacidade e qualidade da Fase 4 chegam aos consumidores.

## Limite e próximo trabalho

A Fase 5 permite especificar o que as engines devem consumir e publicar quando as entradas forem validadas. A Fase 6 deve definir persistência dos 10 dias e ocorrências excepcionais, sem decidir ou apagar os limites desta fase.
