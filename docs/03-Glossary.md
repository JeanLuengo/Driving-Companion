> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Glossário

| Termo | Definição canônica |
| --- | --- |
| Driving Companion | Produto Android que complementa o veículo e a experiência de direção. |
| Home | Tela musical principal; não é um cluster ou uma tela de navegação. |
| Driver Intent | Estimativa normalizada da demanda do motorista sobre o veículo agora. |
| Health | Condição e tendência mecânica/elétrica, independente da intenção. |
| Theme Engine | Traduz estados de domínio em paleta, gradiente, brilho, glow e shift lights. |
| Audio Engine | Expõe mídia e espectro de frequências sem acoplar a UI a um player. |
| Rule Engine | Converte métricas e contexto em eventos de severidade definida. |
| Snapshot | Evidência compacta associada a um evento, contendo contexto de tempo e métricas. |
| Ring buffer | Janela limitada de amostras em memória, usada para contextualizar eventos. |
| Stale | Estado que perdeu validade por idade, timeout ou desconexão. |
| PID | Parâmetro OBD solicitado pelo app à ECU via adaptador. |
| Scheduler adaptativo | Política que altera consultas de PIDs conforme estado, prioridade e capacidade. |
| Glanceability | Capacidade de compreender uma informação com olhada breve e segura. |
| Ortogonalidade informacional | Cada informação usa seu próprio canal visual principal. |

Termos sem definição neste arquivo não devem virar nomes de classes, fluxos ou telas sem uma decisão explícita.
