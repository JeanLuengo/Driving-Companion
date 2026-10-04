> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Rule Engine

Rule Engine avalia métricas normalizadas, estados derivados, duração, tendência e contexto. Produz eventos; não renderiza UI nem consulta o adaptador.

```mermaid
flowchart LR
  M[Raw / derived metrics] --> R[Rule Engine]
  R --> E[Event]
  E --> U[UI]
  E --> N[Notification]
  E --> P[Snapshot persistence]
```

Uma regra contém condição, duração, severidade, explicação, dados a capturar e ação. Regras devem ser configuráveis e testáveis, com versionamento de sua origem. A primeira fase não exige linguagem YAML pública; exige um modelo de regra desacoplado de widgets.
