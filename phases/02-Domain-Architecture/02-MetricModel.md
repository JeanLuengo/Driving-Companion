> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Metric Model
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Modelo de métricas

Uma métrica normalizada deve conter, no mínimo:

```kotlin
MetricValue<T>(
  value: T?, unit: Unit,
  observedAt: Instant,
  source: MetricSource,
  quality: MetricQuality
)
```

`MetricQuality` distingue `VALID`, `STALE`, `UNAVAILABLE`, `MALFORMED`, `OUT_OF_RANGE` e `ESTIMATED`. A ausência de valor não é exceção; é estado de domínio.

Derivações — como boost calculado por MAP menos referência atmosférica — devem preservar entradas, fórmula, unidade e incerteza. Nenhum provider deve receber `Double` cru quando poderia receber métrica com qualidade e tempo.

O repositório publica estado imutável por `StateFlow`. Ele não inicia polling nem persiste dados por conta própria.
