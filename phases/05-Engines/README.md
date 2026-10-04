# Fase 05 — Engines

Status: sete documentos redigidos; revisão documental concluída.  
Fonte: [DECISIONS.md](../../DECISIONS.md).  
Plano geral: [DOCUMENTATION_PLAN.md](../../DOCUMENTATION_PLAN.md).

## Escopo documental

Driver Intent, Health, áudio, tema, regras, Coach, navegação e notificações.

| Documento | Foco |
| --- | --- |
| [DriverIntentEngine](DriverIntentEngine.md) | Responsabilidade, entradas qualificadas e saída de intenção. |
| [HealthEngine](HealthEngine.md) | Tradução de condição, incerteza e pontos de atenção. |
| [AudioEngine](AudioEngine.md) | Metadados, espectro e degradação de mídia. |
| [ThemeEngine](ThemeEngine.md) | Cor gradual de condução sem alterar a música. |
| [RuleEngine](RuleEngine.md) | Eventos candidatos, evidência e separação de renderização. |
| [DriverCoach](DriverCoach.md) | Orientações úteis, não invasivas e contextualizadas. |
| [ExternalActions](ExternalActions.md) | Navegação e notificações como capacidades externas condicionais. |

## Critério de saída

Contratos e testes de domínio redigidos; algoritmos, limiares e entradas dependentes de evidência permanecem explícitos.

## Revisão

[REVIEW.md](REVIEW.md) registra cobertura, invariantes e pendências. Esta fase não aprova fórmula de intenção, score de Health, regra mecânica, texto de alerta, player, provedor de navegação ou entrega de notificação.

## Controle de decisões

Estes documentos organizam o trabalho; não aprovam algoritmos, bibliotecas, fórmulas, limiares ou capacidades ainda não decididas. Consulte [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md). Uma revisão de consistência não equivale à validação de hardware nem à aprovação de novas decisões.
