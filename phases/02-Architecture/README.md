# Fase 02 — Arquitetura

Status: nove documentos redigidos; revisão documental concluída.  
Fonte: [DECISIONS.md](../../DECISIONS.md).  
Plano geral: [DOCUMENTATION_PLAN.md](../../DOCUMENTATION_PLAN.md).

## Escopo documental

| Documento | Foco |
| --- | --- |
| [Architecture](Architecture.md) | Fronteiras e princípios de dependência. |
| [SystemOverview](SystemOverview.md) | Capacidades e degradação. |
| [DataFlow](DataFlow.md) | Leituras, estados, intenções e registros. |
| [ModuleCommunication](ModuleCommunication.md) | Tipos de comunicação permitidos. |
| [Providers](Providers.md) | Estados de domínio e limites. |
| [Repository](Repository.md) | Fontes, estados atuais e histórico. |
| [DependencyGraph](DependencyGraph.md) | Direções de dependência. |
| [EventBus](EventBus.md) | Eventos conceituais e garantias. |
| [StateMachine](StateMachine.md) | Sessão, capacidades e transições. |

## Critério de saída

Fronteiras, contratos e estados estão definidos como referência. Propostas técnicas permanecem identificadas como tais; decisões pendentes estão em [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md).

## Revisão

[REVIEW.md](REVIEW.md) registra cobertura, pendências e limites. O resultado não confirma comportamento Android, conectividade OBD, mídia ou desempenho em dispositivo real.

## Próxima fase

[Fase 03 — Android](../03-Android/README.md) deve documentar a plataforma, permissões, ciclo de vida e validação do fluxo de ativação automática.
