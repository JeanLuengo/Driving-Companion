> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Performance and App Observability
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Performance e observabilidade do aplicativo

O próprio Driving Companion deve ser observável: medir taxa efetiva de PIDs, timeout, staleness, frequência de recomposição, uso de CPU/RAM, tamanho de buffer, escrita de snapshots e estados de sessão.

## Regras de orçamento

- Scheduler adapta polling; não existe timer global para todos os dados.
- Provider recalcula somente quando input relevante mudou materialmente.
- Health e Coach acordam por evento, janela lenta ou fim de viagem.
- Theme reage a estado e termina animação; visualizador é o único loop contínuo permitido durante reprodução.
- Persistência ocorre por resumo/evento, não por amostra.

Todo PR que eleve polling, CPU, RAM, I/O, permissão ou retenção precisa declarar impacto medido e benefício ao usuário. As metas numéricas ficam em `../../docs/14-PerformanceBudget.md` até a validação em hardware.
