> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Architecture
phase: 01-foundation
status: approved
version: 0.1
---

# Arquitetura

```mermaid
flowchart LR
  AP[Android Providers] --> MR[Metric Repository]
  OBD[ELM327 / OBD Driver] --> SCH[PID Scheduler]
  SCH --> MR
  MR --> DI[Driver Intent]
  MR --> HE[Health]
  AP --> AE[Audio]
  DI --> TE[Theme]
  AE --> TE
  HE --> RE[Rule Engine]
  TE --> UI[Compose UI]
  RE --> EV[Events, snapshots, notifications]
```

Fronteiras são obrigatórias: UI não consulta PIDs; Theme não consulta sensores; Health não define a paleta de Driver Intent; Scheduler não interpreta saúde; Rule Engine não renderiza widgets. Os estados trafegam por `StateFlow` e a fronteira OBD é o único lugar de polling, sempre governado pelo scheduler.

Cada componente deve conseguir ser testado com entradas falsas e relógio controlado. Ver `../../docs/02-Architecture.md` para o fluxo detalhado.
