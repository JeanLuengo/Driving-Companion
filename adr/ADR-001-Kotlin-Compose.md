> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# ADR-001 — Kotlin e Jetpack Compose

Status: aceito.

## Contexto

O produto depende profundamente de Bluetooth, MediaSession, permissões, ciclo de vida, wake locks e serviços Android, além de UI de baixa latência.

## Decisão

Usar Kotlin e Jetpack Compose como stack primária.

## Consequência

Integrações de plataforma permanecem nativas e a UI conserva estado declarativo por StateFlow. Flutter não é a base atual; uma reavaliação exigiria ADR novo e prova de equivalência das integrações.
