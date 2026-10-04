---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Fluxo de dados

## Objetivo

Estabelecer como uma leitura do veículo ou evento de mídia chega à interface sem permitir que a UI dependa de transporte, e como solicitações de interface retornam sem violar as responsabilidades.

## Fluxo de telemetria

```mermaid
sequenceDiagram
  participant UI as UI
  participant D as Diagnóstico
  participant S as Scheduler
  participant A as Aquisição OBD
  participant M as Estado de métricas
  participant H as Health
  participant R as Regras
  participant P as Histórico

  UI->>D: abrir diagnóstico
  D->>S: solicitar investigação
  S->>A: consultas priorizadas
  A->>M: leitura bruta + unidade + instante + qualidade
  M->>H: métricas qualificadas
  H->>R: estado e contexto
  R->>P: ocorrência candidata, se aplicável
  M-->>UI: estado disponível/limitado
  H-->>UI: explicação e estado de saúde
```

A sequência é uma referência. O Scheduler ainda não possui critérios, frequências ou conjunto de PIDs decididos.

## Fluxo de áudio e aparência

```mermaid
flowchart LR
  MEDIA[Origem de mídia] --> ASTATE[Estado de áudio]
  ASTATE --> SPECTRUM[Espectro: bandas e disponibilidade]
  INTENT[Driver Intent] --> APPEAR[Estado visual]
  SPECTRUM --> UI[Home]
  ASTATE --> UI
  APPEAR --> UI
```

O áudio controla a amplitude e a ordem do espectro. A intenção controla a aparência em gradiente. O estado visual não modifica as bandas recebidas.

## Contrato mínimo de leitura

Toda leitura que sai da aquisição precisa carregar, conceitualmente:

| Campo | Propósito |
| --- | --- |
| identificador de métrica | distinguir origem e semântica |
| valor e unidade | manter conteúdo lido |
| instante de observação | permitir avaliar idade |
| qualidade | expressar válido, ausente, inválido, obsoleto ou indisponível |
| origem | distinguir adaptador, cálculo futuro ou entrada de plataforma |
| contexto de aquisição | associar solicitação/sessão quando disponível |

Os tipos exatos, conversão de unidades e catálogo de qualidades são pendências OPEN-006–008.

## Fluxo de comandos

UI emite intenções de usuário, não operações de infraestrutura:

| Intenção | Destino lógico | Resultado esperado |
| --- | --- | --- |
| abrir diagnóstico | orquestração/scheduler | muda demanda de investigação |
| consultar histórico | histórico | retorna registros ou limitação |
| controlar reprodução | capacidade de mídia | ação aceita, recusada ou indisponível |
| abrir navegação | capacidade de navegação | solicita o provedor configurado |

A forma concreta de comando e resposta depende das validações Android da Fase 3.

## Invariantes

- Dado ausente nunca passa por normalização como leitura real.
- A UI não consulta o adaptador.
- Health não altera Driver Intent.
- O caminho de persistência não substitui a janela regular de 10 dias.
- Um evento grave não prova automaticamente um diagnóstico mecânico.

## Referências

[Comunicação](ModuleCommunication.md) · [Repository](Repository.md) · [OPEN-008](../../TODO_ARCHITECTURE.md)
