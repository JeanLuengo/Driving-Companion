> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Audio Engine

## Responsabilidade

Publicar estado da MediaSession e bins de frequência quando a plataforma os disponibilizar.

## Saída

`MediaState` (metadata, playback, position, controls) e `SpectrumState` (bins normalizados, timestamp, disponibilidade).

## Regras

- sem reprodução, visualizador não atualiza continuamente;
- sem FFT, Home continua funcional e informa modo degradado quando necessário;
- bins preservam ordenação de baixa para alta frequência;
- Audio Engine não consome OBD nem escolhe paleta do veículo.
