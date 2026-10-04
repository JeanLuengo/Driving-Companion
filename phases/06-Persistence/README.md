# Fase 06 — Persistência

Status: sete documentos redigidos; revisão documental concluída.  
Fonte: [DECISIONS.md](../../DECISIONS.md).  
Plano geral: [DOCUMENTATION_PLAN.md](../../DOCUMENTATION_PLAN.md).

## Escopo documental

Histórico, ocorrências, snapshots, retenção, armazenamento e exportação.

| Documento | Foco |
| --- | --- |
| [HistoryModel](HistoryModel.md) | Registros regulares dos 10 dias e suas fronteiras. |
| [ExceptionalOccurrences](ExceptionalOccurrences.md) | Ocorrências persistentes e evidência contextual. |
| [SnapshotContract](SnapshotContract.md) | Conteúdo e integridade de um snapshot, sem esquema fechado. |
| [RetentionPolicy](RetentionPolicy.md) | Corte, limpeza e itens que exigem decisão. |
| [StorageBoundary](StorageBoundary.md) | Contratos de armazenamento, falha e isolamento. |
| [ExportAndSharing](ExportAndSharing.md) | Compartilhamento explícito com mecânico ou IA. |
| [DataGovernance](DataGovernance.md) | Minimização, acesso, exclusão e lacunas de privacidade. |

## Critério de saída

Contratos preservam 10 dias regulares e ocorrências excepcionais. Corte operacional, banco, formato, privacidade e política de dados a aprovar estão identificados.

## Revisão

[REVIEW.md](REVIEW.md) separa o que DEC-027–028 já exigem das escolhas de implementação que continuam abertas. A fase não escolhe banco, criptografia, backup, resolução de telemetria, prazo de ocorrência ou formato de exportação.

## Controle de decisões

Estes documentos organizam o trabalho; não aprovam banco, bibliotecas, formato, prazo, criptografia ou capacidades ainda não decididas. Consulte [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md). Uma revisão de consistência não equivale à aprovação de novas decisões.
