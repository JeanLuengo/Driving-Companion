---
phase: 7
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Energy Bar

## Objetivo

Representar energia/solicitação da condução em barra superior independente do espectro (DEC-018). Ela traduz Driver Intent, não RPM, velocidade, temperatura, Health ou áudio.

| Entrada | Efeito permitido |
| --- | --- |
| Intent qualificado | preenchimento/aparência conforme escala futura |
| Intent limitado | estado limitado, não energia baixa artificial |
| Health sério | alerta em superfície própria, não alteração de significado da barra |
| áudio | nenhum efeito na energia |

Quantidade de segmentos, preenchimento, brilho, corte e piscar não foram aprovados (OPEN-009/017). Se for necessário reforçar alerta crítico, ele precisa ter semântica textual e canal próprio.

## Referências
[Driver Intent](../05-Engines/DriverIntentEngine.md) · [Tokens](VisualTokens.md) · [OPEN-009, OPEN-017](../../TODO_ARCHITECTURE.md)
