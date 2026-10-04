---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Reconexão e falha de aquisição

## Objetivo

Garantir que uma falha de OBD degrade com segurança, sem loops de consumo, dados inventados ou conclusão mecânica. A política numérica de tentativas, espera, timeout e encerramento depende das medições OPEN-007.

## Separação de eventos

| Evento | Estado publicado | Ação limitada |
| --- | --- | --- |
| Bluetooth desabilitado/sem permissão | transporte indisponível | orientar habilitação/concessão; não tentar conexão |
| adaptador não encontrado | capacidade limitada | oferecer configuração/novo ensaio consciente |
| conexão recusada/caiu | desconectado com causa | encerrar aquisição e qualificar dados anteriores por idade |
| timeout de consulta | métrica inválida ou obsoleta; transporte pode continuar | registrar falha e reduzir plano conforme evidência |
| resposta não interpretável | métrica inválida | não atribuir valor nem suporte universal |
| rádio cai | contexto de rádio mudou | não inferir automaticamente que OBD caiu |

## Máquina de estados de transporte

```mermaid
stateDiagram-v2
  [*] --> ocioso
  ocioso --> conectando: sessão permitida
  conectando --> conectado: transporte confirmado
  conectando --> falhou: erro/timeout
  conectado --> degradado: falhas repetidas ou qualidade insuficiente
  conectado --> ocioso: encerramento normal
  degradado --> conectando: nova tentativa autorizada
  degradado --> ocioso: encerrar sessão/política futura
  falhou --> conectando: nova tentativa autorizada
  falhou --> ocioso: cancelar
```

“Nova tentativa autorizada” significa que a orquestração deve decidir com base na sessão, permissão, consumo e política futura. Não significa reconectar em laço ou iniciar um foreground service para contornar restrições Android.

## Recuperação de UI e dados

Ao cair a conexão, o app preserva último valor somente com timestamp/qualidade; não congela ponteiro como se fosse atual. A Home pode continuar musical e os instrumentos devem revelar indisponibilidade/idade conforme Fase 8. A Health deve comunicar limite de dados, não emitir recomendação como se a coleta continuasse.

## Ensaios

Testar desligamento do Bluetooth, remoção/desligamento do adaptador, perda de rádio, troca de app, bloqueio de tela e retorno após morte de processo. Registrar causa, tempo de detecção, recursos liberados, estado de cada capacidade e comportamento após ação manual. Não tratar uma única falha como parâmetro de política.

## Referências

[Lifecycle da Fase 3](../03-Android/Lifecycle.md) · [Scheduler](AcquisitionScheduler.md) · [Qualidade](DataQuality.md) · [OPEN-002, OPEN-007, OPEN-008](../../TODO_ARCHITECTURE.md)
