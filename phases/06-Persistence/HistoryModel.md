---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Modelo de histórico regular

## Objetivo

Preservar registros consultáveis dos últimos **10 dias** (DEC-027), sem confundir a janela regular com ocorrências excepcionais e sem registrar telemetria irrestrita por padrão.

## Contrato de registro regular

| Campo conceitual | Finalidade |
| --- | --- |
| instante e contexto de sessão | situar a observação sem deduzir viagem inexistente |
| perfil de capacidade | explicar qual telefone/veículo/adaptador produziu o dado |
| métricas/estado relevantes | suportar consulta posterior quando disponíveis |
| qualidade e idade | impedir que dado ausente pareça medida confiável |
| versão de regra/derivação | permitir interpretar um resultado no futuro |
| origem de armazenamento | investigar falhas sem expor conteúdo indevido |

O conjunto de métricas, resolução, agregação, limites de tamanho e identificação de sessão não está decidido. O contrato permite que a Fase 6 descreva necessidades sem adotar coleta de alta frequência ou um banco específico.

## Separação obrigatória

```mermaid
flowchart LR
  A[leitura/estado qualificado] --> R[histórico regular: 10 dias]
  A --> E[evento candidato]
  E --> X[ocorrência excepcional persistente]
  R --> C[consulta no app]
  X --> C
```

Histórico regular é removido segundo política de corte futura. Uma ocorrência excepcional pode conservar seu contexto além da janela regular (DEC-028). Não é permitido apagar uma ocorrência apenas porque seus registros regulares associados alcançaram o décimo dia.

## Limites de interpretação

Um registro não demonstra diagnóstico mecânico. Métrica indisponível, inválida ou obsoleta deve manter essa qualidade no histórico. O próprio histórico não dá permissão para compartilhar dados, enviar para IA ou reter localização/dados pessoais.

## Decisões ainda necessárias

OPEN-013 definirá se “10 dias” significa janela móvel de 240 horas ou dias de calendário, timezone, momento de corte, resolução e limpeza. OPEN-015 definirá banco, buffer e formato. Até haver decisão, nenhum processo deve substituir os 10 dias por TTL/cota arbitrários.

## Referências

[Retenção](RetentionPolicy.md) · [Ocorrências](ExceptionalOccurrences.md) · [OPEN-013, OPEN-015](../../TODO_ARCHITECTURE.md)
