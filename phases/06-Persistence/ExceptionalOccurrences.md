---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Ocorrências excepcionais

## Objetivo

Preservar casos excepcionais além do histórico regular e permitir revisar/compartilhar contexto com mecânico ou IA (DEC-028). Uma ocorrência relevante também pode ser notificada, sujeita à política de alertas.

## Contrato de ocorrência

| Elemento | Necessidade |
| --- | --- |
| identificador e instante | localizar o ocorrido sem depender de UI transitória |
| evento/regra de origem e versão | explicar por que foi criado |
| severidade candidata e incerteza | evitar transformar sinal em diagnóstico certo |
| contexto temporal limitado | permitir revisar antes/durante/depois sem definir duração ainda |
| métricas, unidades e qualidade | conservar evidência interpretável |
| perfil/capacidades | limitar generalização para outro veículo/adaptador |
| estado de exportação/exclusão | oferecer controle posterior ao usuário |

O evento é excepcional somente depois de uma política de classificação futura. Erro de Bluetooth, valor ausente ou crash do aplicativo não deve gerar automaticamente ocorrência persistente de saúde.

## Ciclo de vida conceitual

```mermaid
stateDiagram-v2
  [*] --> candidata
  candidata --> persistida: política aceita evento
  candidata --> descartada: evidência insuficiente/política rejeita
  persistida --> consultada
  consultada --> exportada: ação explícita
  persistida --> removida: exclusão autorizada/política futura
  exportada --> removida
```

Persistida não significa imutável: a pessoa usuária deve poder ter controle de exclusão conforme política a definir. Exportada registra apenas que houve ação do usuário; não prova entrega ao destinatário nem autoriza reenvio automático.

## Relação com notificações

O evento pode ser elegível a notificação, mas persistência e notificação são efeitos separados. Uma notificação negada/indisponível não apaga evidência; uma ocorrência persistida não autoriza interromper a pessoa usuária. OPEN-012 define entrega; OPEN-014 define classificação, conteúdo, prazo e exclusão.

## Referências

[Snapshot](SnapshotContract.md) · [Exportação](ExportAndSharing.md) · [Rule Engine](../05-Engines/RuleEngine.md) · [OPEN-012, OPEN-014](../../TODO_ARCHITECTURE.md)
