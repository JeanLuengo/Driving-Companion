---
phase: 7
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Movimento, legibilidade e acessibilidade

## Princípios

Minimalismo e uma olhada (DEC-014) exigem movimento significativo e leitura que não dependa só de cor. O espectro é a única atualização visual contínua prevista; transições de intenção são graduais, canceláveis e não acumulam filas.

| Situação | Regra |
| --- | --- |
| mudança de Intent | interpolar aparência suavemente, sem alterar áudio |
| dado limitado | texto/ícone/estado além de cor |
| Health/alerta | superfície e linguagem próprias, sem piggyback na paleta |
| controles de música | tamanho e contraste voltados à ação rápida |
| reduzir movimento | preferência e comportamento final a definir/testar |

Contraste, tamanhos mínimos, área de toque, suporte leitor de tela, vibração e redução de movimento precisam de critérios mensuráveis na Fase 8/OPEN-017. Este documento não assume que uma cor ou ponteiro seja acessível para todos.

## Referências
[Princípios UX](../01-Product-DNA/07_UserExperiencePrinciples.md) · [Composição](Composition.md) · [OPEN-017](../../TODO_ARCHITECTURE.md)
