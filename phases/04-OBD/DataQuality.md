---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Qualidade e idade das leituras

## Objetivo

Dar significado verificável a uma leitura antes que ela chegue a Home, Health, Coach ou histórico. OPEN-008 ainda precisa definir valores temporais e apresentação final; esta fase estabelece os campos e as proibições.

## Contrato mínimo

| Campo | Obrigatório para | Propósito |
| --- | --- | --- |
| valor e unidade | leitura potencialmente válida | preservar medida e semântica |
| instante de observação | toda leitura/resposta | calcular idade sem adivinhação |
| instante de recepção | transporte quando disponível | investigar atraso e reconexão |
| qualidade | toda publicação | distinguir sucesso, ausência, erro e obsolescência |
| origem/perfil | toda métrica | evitar confundir fonte, veículo ou adaptador |
| erro/causa segura | falha/limitação | permitir recuperação e diagnóstico do aplicativo |

## Estados de qualidade

| Estado conceitual | Significado | Permitido na interface |
| --- | --- | --- |
| `válida` | resposta aceita para o perfil e idade dentro do limite futuro | mostrar valor com unidade |
| `obsoleta` | último valor existe, mas já ultrapassou idade definida | mostrar somente se a UI explicar idade/limite |
| `ausente` | não há leitura para a métrica | estado indisponível, nunca zero |
| `nãoSuportada` | perfil comprovou ausência do sinal | explicar limitação do veículo/adaptador |
| `inválida` | resposta ou conversão falhou | informar falha sem expor dado como medido |
| `transporteIndisponível` | conexão/permissão impede aquisição | explicar conexão/ação necessária |

Os nomes finais dos tipos e a duração que torna algo `obsoleta` não foram aprovados. A UI não pode disfarçar todos esses estados sob o mesmo rótulo de “sem dados”, pois isso impede investigar a causa.

## Consumo por engines

Driver Intent, Health e Coach precisam receber qualidade junto do valor. Um algoritmo futuro pode recusar uma entrada obsoleta ou produzir resultado limitado, mas não pode implicitamente tratar ausência como condição normal/segura. Um alerta grave também não pode afirmar diagnóstico só porque uma leitura isolada existe.

## Histórico

DEC-027 exige 10 dias regulares; DEC-028 exige persistência de ocorrências excepcionais. A Fase 6 definirá a política de armazenamento. Esta fase exige que registros mantenham qualidade, idade e perfil suficientes para interpretar o que foi observado, sem transformar cada erro técnico em ocorrência excepcional.

## Referências

[Fluxo de dados da Fase 2](../02-Architecture/DataFlow.md) · [Catálogo de sinais](SignalCatalog.md) · [OPEN-008, OPEN-013–015](../../TODO_ARCHITECTURE.md)
