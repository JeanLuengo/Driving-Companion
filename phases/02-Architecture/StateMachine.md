---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Máquina de estados

## Objetivo

Modelar o ciclo da experiência sem supor que todas as capacidades estão disponíveis ao mesmo tempo. A máquina descreve comportamento de produto; implementação Android e permissões serão validadas na Fase 3.

## Estado de sessão

```mermaid
stateDiagram-v2
  [*] --> Idle
  Idle --> Starting: rádio disponível ou início explícito
  Starting --> Active: capacidade mínima disponível
  Starting --> Degraded: capacidade parcial ou falha recuperável
  Starting --> Idle: cancelado ou indisponível
  Active --> Degraded: perda parcial
  Degraded --> Active: capacidade recuperada
  Active --> Stopping: fim da experiência
  Degraded --> Stopping: fim da experiência
  Stopping --> Idle: trabalhos liberados
```

“Capacidade mínima” ainda precisa ser definida. O produto exige Home musical e telemetria complementar, mas não estabelece neste momento se áudio e OBD são ambos requisitos para declarar `Active`.

## Estados de capacidade

Cada capacidade usa seu próprio estado. Exemplo conceitual:

```mermaid
stateDiagram-v2
  [*] --> Unavailable
  Unavailable --> Requesting
  Requesting --> Available
  Requesting --> Limited
  Available --> Limited: falha parcial / dado obsoleto
  Limited --> Available: recuperação
  Available --> Unavailable: encerramento ou perda
  Limited --> Unavailable: encerramento
```

- **Unavailable:** não existe capacidade utilizável.
- **Requesting:** solicitação em andamento.
- **Available:** capacidade opera conforme seu contrato.
- **Limited:** existe apenas parcialmente, com qualidade/limite explícito.

Os nomes não fixam enum, classes ou transições Android.

## Estados de dado

Uma métrica observada pode ser válida, ausente, inválida, obsoleta ou indisponível. A taxonomia final, duração de obsolescência e como cada tela comunica isso são pendências OPEN-008 e OPEN-017.

## Regras de transição

| Situação | Resultado arquitetural |
| --- | --- |
| Rádio fica disponível | sessão pode iniciar; não pressupõe OBD/mídia. |
| OBD falha durante reprodução | sessão pode ficar degradada; mídia não deve parar por isso. |
| Mídia perde acesso ao espectro | espectro não é simulado; telemetria pode continuar. |
| Diagnóstico é aberto | eleva demanda de investigação sem mudar Driver Intent. |
| Ocorrência excepcional | gera registro conforme política, sem apagar logs regulares. |
| Sessão termina | solicita cancelamento de trabalhos e exposição de estado final. |

## Cenários para validar

- início manual sem rádio;
- rádio disponível com OBD ausente;
- OBD disponível com mídia limitada;
- perda e recuperação de uma capacidade;
- diagnóstico aberto durante estado degradado;
- encerramento durante consulta;
- evento excepcional perto da expiração do histórico.

A escolha de quais cenários são suportados no primeiro release pertence ao recorte de implementação, OPEN-021.

## Referências

[System Overview](SystemOverview.md) · [Data Flow](DataFlow.md) · [OPEN-002/008](../../TODO_ARCHITECTURE.md)
