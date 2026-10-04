> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Android Platform
phase: 01-foundation
status: approved-with-validation
version: 0.1
---

# Android e sessão de direção

O aplicativo administra uma sessão, não presume que o telefone esteja sempre em modo carro. A conexão Bluetooth do rádio pode ser gatilho, mas cada capacidade — OBD, mídia, navegação, permissões, tela — possui estado independente.

`IDLE → STARTING → ACTIVE | DEGRADED → STOPPING → IDLE` é o ciclo base. Uma queda de OBD durante música não deve encerrar a Home; uma perda de mídia não deve impedir Health; ao encerrar, jobs, conexões e qualquer configuração reversível são liberados.

Auto-start, DND, brilho, wake lock, Bluetooth e Visualizer variam por API/fabricante. A Fase 02 deve validar essas capacidades em hardware antes de comprometer o comportamento ao usuário.
