---
phase: 7
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Espectro musical

## Semântica imutável

Barras verticais: graves à esquerda, médios no centro e agudos à direita. Altura e movimento vêm exclusivamente da música (DEC-015); Driver Intent pode fornecer cor/atmosfera gradual, mas não deformar o sinal (DEC-016).

| Estado | Comportamento visual |
| --- | --- |
| bandas disponíveis | renderizar ordem e amplitude recebidas |
| áudio sem sinal | estado musical inativo, sem telemetria simulada |
| análise indisponível/negada | explicar disponibilidade de forma concisa |
| mídia sem metadados | preservar o espectro somente se ele existir; não inventar título |

Taxa, número de bandas, decay, arte e fallback concreto dependem de OPEN-005/017. Animação contínua fica limitada ao visualizador real; não criar loops decorativos paralelos.

## Referências
[Audio Engine](../05-Engines/AudioEngine.md) · [Mídia Android](../03-Android/MediaSession.md) · [OPEN-005, OPEN-017](../../TODO_ARCHITECTURE.md)
