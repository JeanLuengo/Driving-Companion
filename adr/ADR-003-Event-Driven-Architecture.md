> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# ADR-003 — Arquitetura orientada a eventos

Status: aceito.

## Decisão

Providers publicam estados via StateFlow; consumidores reagem a mudanças materiais. Polling existe apenas na fronteira OBD e é governado pelo scheduler adaptativo.

## Consequência

Não existe loop global que atualiza todos os dados e redesenha toda a UI. Isso reduz custo e facilita testes, mas exige contratos claros de staleness, cancelamento e eventos.
