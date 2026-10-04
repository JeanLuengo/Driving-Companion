> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Rule Engine

## Objetivo

Produzir eventos confiáveis a partir de estados normalizados, sem acoplar regra a widget, banco ou notificação.

## Contrato mínimo

Entrada: métricas normalizadas, contexto de viagem, qualidade e tendências.  
Saída: `RuleEvent(id, severity, explanation, evidence, snapshotRequest, timestamp)`.

## Critérios de aceitação

- regra é determinística e coberta por testes de borda;
- severidade requer evidência e duração quando aplicável;
- eventos preservam as métricas que justificam sua explicação;
- eventos de baixa relevância não acordam módulos caros nem persistem dados extensos.
