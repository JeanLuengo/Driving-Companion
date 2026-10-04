> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Data Pipeline
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Pipeline de dados em tempo real

```mermaid
flowchart LR
  BT[Bluetooth transport] --> OBD[ELM327 Driver]
  OBD --> S[PID Scheduler]
  S --> N[Metric Normalizer]
  N --> R[Metric Repository]
  R --> I[Driver Intent Provider]
  R --> H[Health Provider]
  M[MediaSession / Visualizer] --> A[Audio Provider]
  I --> T[Theme Provider]
  A --> T
  H --> E[Rule Engine]
  E --> P[Persistence]
  E --> U[Alerts / Coach]
  T --> C[Compose UI]
```

Cada etapa possui uma única responsabilidade. A UI não consulta PID; o scheduler não interpreta saúde; Theme não conhece transporte; eventos não bloqueiam renderização. O pipeline deve propagar valor, unidade, timestamp, qualidade e origem para que nenhum estado pareça mais confiável do que é.

Falha parcial é normal: música pode continuar sem OBD, Health pode entrar em `UNKNOWN` sem interromper Home, e dados stale podem ser mostrados apenas quando sinalizados adequadamente.
