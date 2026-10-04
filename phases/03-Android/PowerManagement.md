---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Energia e uso de recursos Android

## Objetivo

Converter DEC-024–026 em regras de desenho verificáveis. Esta fase não fixa orçamento numérico: a Fase 9 deve defini-lo a partir de medições no telefone e no fluxo de direção reais.

## Princípios operacionais

| Recurso | Regra agora | Medição/decisão posterior |
| --- | --- | --- |
| Bluetooth OBD | conectar e consultar conforme demanda adaptativa, não por varredura contínua | PIDs, cadência, timeout e reconexão da Fase 4 |
| Rádio Bluetooth | usar como contexto de sessão, não como licença para trabalho contínuo | confiabilidade por telefone/rádio |
| Espectro | capturar somente quando é exibido e suportado | taxa de captura e custo de CPU |
| Diagnóstico completo | disparar pela abertura da área de diagnóstico | conjunto de consultas e duração da prioridade |
| Persistência | registrar o necessário para 10 dias e ocorrências excepcionais | agregação, limpeza e banco da Fase 6 |
| Serviço em primeiro plano | somente para operação contínua justificada | decisão de uso, notificação e efeito de bateria |

## Não usar otimização de bateria como atalho

Não há decisão para pedir isenção de otimização de bateria. Uma isenção altera expectativa do usuário e precisa de necessidade técnica demonstrada, escopo limitado e decisão explícita. A existência de Companion Device Manager também não elimina a necessidade de justificar consumo, monitorar falhas e validar o adaptador real.

## Ciclo de trabalho proposto para medição

O seguinte é um modelo de experimento, não algoritmo aprovado:

```mermaid
flowchart LR
  A[capacidade/sessão] --> B{demanda atual}
  B -->|Home musical| C[mídia somente se disponível]
  B -->|sessão OBD| D[consultas essenciais]
  B -->|diagnóstico aberto| E[investigação ampliada]
  B -->|sem sessão| F[encerrar/reduzir recursos]
  C --> G[medir CPU, energia e falhas]
  D --> G
  E --> G
```

## Indicadores para a Fase 9

Cada ensaio deve associar aparelho, versão Android, bateria, rota de áudio, adaptador OBD, duração, tela/sessão e permissões aos seguintes indicadores: consumo de bateria, uso de CPU, tempo de conexão/reconexão, falhas, retenção de processo, taxa de leitura útil e custo do espectro. Comparar com uma linha de base sem sessão, não apenas entre versões do app.

## Referências

- [Background optimization — Android Developers](https://developer.android.com/topic/performance/background-optimization)
- [Data transfer background task options — Android Developers](https://developer.android.com/develop/background-work/background-tasks/data-transfer-options)
- [Foreground service](ForegroundService.md) · [Media session](MediaSession.md) · [OPEN-007, OPEN-018](../../TODO_ARCHITECTURE.md)
