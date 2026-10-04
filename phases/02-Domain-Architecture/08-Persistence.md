> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Persistence
phase: 02-domain-architecture
status: approved-pending-retention
version: 0.1
---

# Persistência

O sistema mantém uma janela recente em RAM para contextualizar eventos. Persistência regular guarda resumos de viagem e eventos; não amostras de RPM a cada ciclo.

## Política

- `INFO`: pode não persistir telemetria contextual.
- `WARNING`: persiste evento e evidência reduzida.
- `CRITICAL`: solicita snapshot completo disponível, respeitando cota e privacidade.
- Histórico comum segue TTL/cota; eventos preservados seguem política explícita.

Falha de banco não pode bloquear UI ou derrubar sessão. Um export é uma ação explícita e produz pacote compacto com regra, severidade, dados e tempo — não um log massivo por padrão.
