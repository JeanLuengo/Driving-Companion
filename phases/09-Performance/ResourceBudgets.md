---
phase: 9
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Orçamentos de recursos

## Template de decisão

| Recurso | Indicador | Baseline | Medido | Orçamento proposto | Estado |
| --- | --- | --- | --- | --- | --- |
| bateria | consumo por duração/workload | pendente | pendente | pendente | OPEN-018 |
| CPU | uso/distribuição por workload | pendente | pendente | pendente | OPEN-018 |
| memória | estável/pico após aquecimento | pendente | pendente | pendente | OPEN-018 |
| renderização | frames lentos/jank no dispositivo | pendente | pendente | pendente | OPEN-018 |
| armazenamento | crescimento regular/ocorrências | pendente | pendente | pendente | OPEN-013–015/018 |
| latência OBD | consulta útil/timeout | pendente | pendente | pendente | OPEN-007/018 |

Nenhum campo pendente pode ser preenchido por números dos documentos legados ou por expectativa. O orçamento deve ser proposto depois da medição e aprovado considerando impacto funcional; cortar o histórico abaixo de 10 dias ou perder ocorrência excepcional não é otimização aceitável.

## Referências
[Gates](PerformanceGates.md) · [Retenção](../06-Persistence/RetentionPolicy.md) · [OPEN-018](../../TODO_ARCHITECTURE.md)
