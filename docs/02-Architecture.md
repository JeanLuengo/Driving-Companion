> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Arquitetura

## Fluxo de dados

```mermaid
flowchart LR
  A[Android / Bluetooth / MediaSession / GPS] --> B[Hardware providers]
  O[ELM327] --> P[OBD Driver]
  P --> S[PID Scheduler]
  S --> N[Metric Normalizer]
  B --> N
  N --> D[Domain providers]
  D --> I[Driver Intent]
  D --> H[Health]
  D --> AU[Audio]
  I --> T[Theme]
  H --> R[Rule Engine]
  AU --> T
  T --> U[Compose UI]
  R --> E[Events / snapshots / notifications]
```

## Regras de fronteira

- OBD Driver conhece comandos e respostas; não conhece UI ou regras de saúde.
- Scheduler escolhe quando consultar métricas; não interpreta seus significados.
- Normalizer converte valores brutos em unidades, qualidade e timestamps.
- Providers publicam modelos imutáveis via `StateFlow`.
- Theme recebe apenas estados de domínio e produz tokens visuais.
- Widgets recebem state específico. Um `BoostGauge` não consulta RPM, Spotify ou protocolos Bluetooth.

## Eventos principais

`MetricUpdated`, `VehicleStateChanged`, `DriverIntentChanged`, `HealthEventRaised`, `TripStarted`, `TripEnded`, `ObdConnectionChanged`, `MediaStateChanged` e `SnapshotRequested` são candidatos iniciais. O contrato detalhado pertence a specs, não a esta visão.
