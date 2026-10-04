---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Tela de economia

## Objetivo

Tornar o feedback de eficiência mais pronunciado que na Home (DEC-013), sem inventar score, fórmula, consumo instantâneo ou meta universal.

## Estados

| Estado | Apresentação |
| --- | --- |
| sinais suficientes e cálculo aprovado | estado/explicação de eficiência com período e confiança |
| cobertura parcial | indicar quais conclusões são limitadas |
| sem sinais/fórmula | explicar indisponibilidade; não mostrar nota neutra |
| histórico disponível | contexto temporal conforme Fase 6, sem alterar retenção |

Feedback momentâneo e avaliação histórica não podem usar o mesmo rótulo sem período. Driver Intent mede exigência atual; eficiência é conceito separado (OPEN-010). A tela não deve julgar o motorista nem disparar Coach por conta própria.

## Ações futuras possíveis

Selecionar período, ver explicação e consultar eventos são intenções de UI, não decisões já aprovadas. Metas, gamificação, comparações e recomendações exigem decisão de produto.

## Aceitação

Ausência de dados não vira condução eficiente; a tela identifica período, confiança e fonte; mudança visual não altera espectro ou Health.

## Referências
[Driver Coach](../05-Engines/DriverCoach.md) · [Histórico](../06-Persistence/HistoryModel.md) · [OPEN-010, OPEN-011, OPEN-017](../../TODO_ARCHITECTURE.md)
