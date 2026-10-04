# Fase 03 — Android

Status: oito documentos redigidos; revisão documental concluída.  
Fonte: [DECISIONS.md](../../DECISIONS.md).  
Plano geral: [DOCUMENTATION_PLAN.md](../../DOCUMENTATION_PLAN.md).

## Escopo documental

Integração Bluetooth, mídia, permissões, ciclo de vida, ativação desejada, serviços e energia. A fase distingue comportamento pedido do produto de comportamento comprovado pelo Android.

| Documento | Foco |
| --- | --- |
| [AndroidArchitecture](AndroidArchitecture.md) | Limites entre UI, domínio e adaptadores Android. |
| [ForegroundService](ForegroundService.md) | Quando um serviço visível pode ser necessário e seus limites. |
| [Bluetooth](Bluetooth.md) | Rádio do carro, OBD-II, permissões e estados independentes. |
| [MediaSession](MediaSession.md) | Controles, metadados e espectro sem prometer acesso universal. |
| [Permissions](Permissions.md) | Princípio de mínimo privilégio e momentos de consentimento. |
| [Lifecycle](Lifecycle.md) | Estados da sessão, processo e degradação. |
| [PowerManagement](PowerManagement.md) | Trabalho proporcional à necessidade e medição antes de orçamento. |
| [BackgroundTasks](BackgroundTasks.md) | Ativação em segundo plano, broadcasts e tarefas adiáveis. |

## Critério de saída

Evidência atual de plataforma e testes necessários no dispositivo-alvo foram documentados. A validação de hardware e as escolhas que dependem dela continuam pendentes.

## Revisão

[REVIEW.md](REVIEW.md) registra cobertura, limites e a matriz de validação. O resultado não confirma que o telefone do usuário, o rádio, o adaptador OBD ou um player específico realizam o fluxo desejado.

## Controle de decisões

Estes documentos organizam e limitam o trabalho; não aprovam bibliotecas, versões mínimas, automação total ou capacidades ainda não validadas. Consulte [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md). Uma revisão de consistência não equivale à validação de hardware nem à aprovação de novas decisões.
