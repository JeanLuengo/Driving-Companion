> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Theme
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Theme Engine

Theme recebe estados de domínio já interpretados e produz tokens visuais. Entradas: Driver Intent, estado de áudio, modo da superfície, preferências e alertas autorizados. Saídas: `palette`, `gradient`, `glow`, `brightness`, `shiftLightState` e contraste.

O produto usa interpolação suave e cancelável. Uma alteração rápida de Driver Intent substitui a transição em curso; não cria uma fila de animações. O módulo não tem loops permanentes e não acessa PIDs.

Health crítico mantém comunicação explícita independente da paleta. O objetivo é impedir que “direção intensa” e “condição mecânica preocupante” pareçam o mesmo estado.
