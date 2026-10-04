> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Tech Stack
phase: 01-foundation
status: accepted
version: 0.1
---

# Stack técnica

- **Kotlin:** linguagem principal e integração Android de primeira classe.
- **Jetpack Compose:** UI declarativa e recomposição granular.
- **Coroutines + StateFlow:** concorrência estruturada, cancelamento e estado reativo.
- **ELM327 Bluetooth driver isolado:** protocolo e transporte separados de domínio/UI.
- **MediaSession:** abstração de mídia do Android, não integração fixa a player.
- **SQLite/abstração fina a validar:** eventos, snapshots e histórico limitado.
- **Intents Android:** integração de navegação inicial.

Biblioteca nova requer avaliação de licença, consumo, compatibilidade e alternativa de plataforma. Não introduzir Flutter nesta arquitetura sem ADR que demonstre equivalência para ciclo de vida, mídia, Bluetooth, permissões e observabilidade.
