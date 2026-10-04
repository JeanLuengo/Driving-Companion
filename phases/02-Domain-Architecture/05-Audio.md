> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Audio
phase: 02-domain-architecture
status: approved-with-validation
version: 0.1
---

# Audio Engine

Audio Engine publica duas saídas independentes: estado de mídia (`MediaState`) e espectro (`SpectrumState`). MediaSession é a integração padrão para metadados e controles permitidos; o produto não assume uma API particular de Spotify.

O espectro usa bins ordenados de baixa para alta frequência. Sua altura vem exclusivamente do áudio. O Theme pode alterar paleta e glow, mas jamais deslocar frequência, inverter barras ou usar boost para alterar amplitude.

Sem reprodução, o visualizador deve dormir. Sem acesso a FFT, MediaState continua disponível e a Home degrada sem fingir um espectro. Compatibilidade de Visualizer e permissões será comprovada por dispositivo/player na fase de validação.
