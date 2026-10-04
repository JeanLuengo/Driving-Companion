---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Saúde e diagnóstico

## Objetivo

Mostrar score, pontos de atenção e explicações compreensíveis (DEC-022), permitir investigação completa sob demanda (DEC-025) e revisar ocorrências/Coach sem se apresentar como diagnóstico profissional.

## Hierarquia

1. Estado de cobertura/qualidade dos dados.
2. Score somente quando fórmula/cobertura forem aprovadas.
3. Pontos de atenção com evidência, idade e incerteza.
4. Orientações do Coach e ocorrências persistentes.
5. Dados brutos disponíveis para investigação, com unidade/origem.

Ao abrir diagnóstico, a UI solicita demanda ampliada ao scheduler; sair reduz a demanda. O resultado pode continuar parcial porque adaptador/veículo não prometem todos os sinais.

| Estado | Resposta |
| --- | --- |
| sem OBD/permissão | explicar capacidade e ação possível |
| dados limitados | não mostrar score “bom” por ausência |
| atenção | explicação e evidência; sem causalidade absoluta |
| sério | superfície própria e elegibilidade de notificação conforme política |
| ocorrência | revisar/exportar/excluir conforme Fase 6 |

## Aceitação

Óleo/coolant não alteram Driver Intent; notificação não é disparada diretamente pela tela; exportação exige revisão/ação; score ausente não é substituído por 100/verde.

## Referências
[Health Engine](../05-Engines/HealthEngine.md) · [Ocorrências](../06-Persistence/ExceptionalOccurrences.md) · [OPEN-008, OPEN-011–012](../../TODO_ARCHITECTURE.md)
