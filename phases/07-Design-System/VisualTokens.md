---
phase: 7
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Tokens visuais

## Objetivo

Fazer a UI consumir significado visual, não cores e tamanhos arbitrários. Valores numéricos, fontes, contraste e modo escuro são propostas futuras (OPEN-017).

| Família | Exemplos conceituais | Fonte permitida |
| --- | --- | --- |
| superfície e texto | `surface`, `onSurface`, `muted`, `focus` | modo/legibilidade, não OBD |
| intenção | `intentGradient`, `intentGlow` | Driver Intent qualificado |
| áudio | `spectrumFill`, `spectrumInactive` | Theme + disponibilidade de áudio |
| Health | `healthAttention`, `healthCritical` | severidade explícita, nunca Intent |
| dados limitados | `unavailable`, `stale`, `error` | qualidade de capacidade/métrica |

Azul→verde→amarelo→vermelho é a linguagem decidida de exigência (DEC-017). As cores exatas e seus cortes não são decididos. Cor nunca é a única indicação de condição séria ou indisponibilidade.

## Referências
[Theme Engine](../05-Engines/ThemeEngine.md) · [OPEN-009, OPEN-017](../../TODO_ARCHITECTURE.md)
