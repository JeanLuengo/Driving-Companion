---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Engine de tema e energia

## Objetivo

Converter Driver Intent em uma atmosfera gradual azul→verde→amarelo→vermelho e alimentar a Energy Bar superior (DEC-017–018). O tema não é um indicador de Health, diagnóstico ou nível de áudio.

## Entradas e saídas

| Entrada | Uso | Proibição |
| --- | --- | --- |
| Driver Intent qualificado | selecionar ponto/interpolação visual de condução | não alterar cálculo de Intent |
| estado de capacidade/erro | apresentar limitação em superfície apropriada | não representar falha como condução intensa |
| espectro de áudio | receber a camada musical para composição visual | não mudar amplitude/frequência |

| Saída | Semântica |
| --- | --- |
| tokens de gradiente | transição de exigência da condução |
| estado da Energy Bar | energia independente do espectro |
| parâmetros de transição | aparência suave, cancelável e acessível a definir na Fase 7 |

## Invariantes

- A Energy Bar é separada do espectro.
- As cores do Theme não provam que uma métrica de saúde está boa ou ruim.
- Uma mudança rápida de Intent deve substituir a transição anterior, não formar fila visual.
- A cor pode compor o espectro; a amplitude continua exclusivamente musical.

## Pendências

Tokens, contraste, modo escuro, movimentos, acessibilidade, valores de transição e eventual piscar são OPEN-009 e OPEN-017. A engine define a fronteira; a Fase 7 define o sistema visual mensurável.

## Casos de teste de domínio

Teste interpolação sem degrau brusco, cancelamento de transição, independência do espectro e presença de estado limitado de Intent. O teste não deve escolher cortes de intensidade enquanto a escala de Intent estiver pendente.

## Referências

[Driver Intent](DriverIntentEngine.md) · [Princípios de UX](../01-Product-DNA/07_UserExperiencePrinciples.md) · [OPEN-009, OPEN-017](../../TODO_ARCHITECTURE.md)
