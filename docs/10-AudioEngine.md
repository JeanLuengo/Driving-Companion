> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Audio Engine

Audio Engine consome MediaSession e, quando possível, dados de espectro do Android Visualizer. A fonte de mídia não deve ser acoplada a um player específico.

## Contrato visual

- As barras representam faixas de frequência: grave à esquerda, agudo à direita.
- A altura vem exclusivamente do áudio.
- Paleta e glow podem ser compostos pelo Theme Engine, sem modificar a semântica do espectro.
- Metadados de mídia incluem título, artista, arte, progresso e controles quando a sessão os expuser.

Permissões, limitações por Android/player e fallback sem FFT exigem validação experimental antes do MVP.
