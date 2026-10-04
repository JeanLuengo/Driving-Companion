> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Alerts and Driver Coach
phase: 02-domain-architecture
status: approved-pending-content-policy
version: 0.1
---

# Alertas e Driver Coach

Alertas comunicam eventos relevantes; Coach transforma padrões de viagem em feedback educativo. Ambos consomem eventos do Rule Engine, nunca PIDs crus em loops de UI.

## Política de atenção

- Informações comuns aparecem em Health/Timeline, não como interrupção.
- Warning usa comunicação concisa e evidência disponível.
- Critical tem prioridade e preserva contexto, sem incentivar decisão de condução arriscada.
- Coach é preferencialmente pós-viagem ou sob demanda; seu tom não é punitivo.

Exemplo aceitável: “óleo ainda frio antes de episódios de alta carga; confira o padrão nas últimas viagens”. Exemplo proibido: instrução imperativa baseada em amostra isolada ou diagnóstico definitivo.
