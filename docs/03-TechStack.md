> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Stack técnica

| Área | Decisão | Motivo |
| --- | --- | --- |
| Linguagem | Kotlin | Integração Android de primeira classe |
| UI | Jetpack Compose | Estado declarativo e animações controladas |
| Estado | Coroutines + StateFlow | Fluxo reativo, cancelamento e testes |
| OBD | Driver Bluetooth ELM327 desacoplado | Permite adaptadores e veículos futuros |
| Persistência | SQLite com camada fina a definir | Snapshots, eventos e histórico limitado |
| Mídia | Android MediaSession | Abstrai Spotify e outros players compatíveis |
| Navegação | Intents na primeira fase | Confiabilidade antes de um mapa próprio |

Bibliotecas concretas só entram após avaliação de compatibilidade, custo de recursos e licença.
