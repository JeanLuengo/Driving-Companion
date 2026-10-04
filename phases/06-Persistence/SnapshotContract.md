---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Contrato de snapshot

## Objetivo

Definir o contexto mínimo interpretável para histórico e ocorrência sem fechar tabela, serialização, tamanho de janela ou formato de arquivo.

## Conteúdo mínimo

| Grupo | Conteúdo conceitual |
| --- | --- |
| identidade técnica | versão do app/regra, perfil de capacidade e schema futuro |
| tempo | instante do evento/observação e informação necessária para avaliar idade |
| estado de sessão | conexão e capacidades relevantes, sem presumir continuidade |
| evidência | métricas relevantes, unidade, origem, valor e qualidade |
| interpretação | evento candidato/Health/Coach quando aplicável, com incerteza |
| integridade | campos suficientes para detectar snapshot incompleto ou incompatível |

O snapshot deve conter somente evidência necessária para entender o evento ou o registro consultado. Não é um dump implícito de toda telemetria, conteúdo de áudio, dados pessoais ou dados de outros aplicativos.

## Consistência

Uma escrita parcial ou falha não pode derrubar a sessão de direção, bloquear a UI nem marcar uma ocorrência como completa sem evidência. O armazenamento deve publicar resultado de escrita; a política decide se tenta novamente, mantém candidata em memória ou apresenta limitação. Essa política e transação concreta são OPEN-015.

## Qualidade e compatibilidade

Métrica registrada precisa conservar `válida`, `obsoleta`, `ausente`, `nãoSuportada`, `inválida` ou `transporteIndisponível` conforme o contrato OBD. Versão de esquema/regra evita interpretar retrospectivamente um dado antigo como se usasse a lógica nova. Migrações, compatibilidade e criptografia não estão decididas.

## Referências

[Qualidade OBD](../04-OBD/DataQuality.md) · [Armazenamento](StorageBoundary.md) · [OPEN-008, OPEN-015](../../TODO_ARCHITECTURE.md)
