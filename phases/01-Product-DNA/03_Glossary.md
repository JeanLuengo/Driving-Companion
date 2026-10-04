---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Glossário

## Convenção

Este glossário padroniza a leitura dos documentos, sem selecionar bibliotecas nem algoritmos. Os nomes de componentes da Fase 2 são conceitos de documentação até que seus contratos sejam especificados.

| Termo | Significado neste projeto | Limite |
| --- | --- | --- |
| Home | Tela inicial musical, com cinco grupos na ordem DEC-008. | Não é a tela de diagnóstico. |
| Espectro de áudio | Barras verticais ordenadas por frequência; altura representa a música. | Não é amplitude determinada por boost. |
| Equalizador | Nome informal usado na conversa para o espectro. | Não implica um processador que altera o áudio. |
| Driver Intent | Exigência do motorista sobre o carro naquele momento. | Não é saúde; fórmula e escala ainda não fixadas. |
| Energy Bar | Barra superior inspirada em shifting lights e associada à energia da condução. | Não define por si só um algoritmo de troca de marcha. |
| Health | Condição do veículo e interpretação de métricas para saúde. | Não entra no cálculo de intenção. |
| Health Score | Representação sintética de saúde solicitada para diagnóstico. | Pesos, escala e tratamento de ausência de dados pendentes. |
| Driver Coach | Orientações sobre hábitos que merecem atenção. | Não determina sozinho momento, frequência ou formato dos avisos. |
| OBD-II | Interface de diagnóstico usada como fonte de telemetria. | Não confirma disponibilidade de todos os sinais desejados. |
| PID | Identificador usado na consulta de determinados dados diagnósticos. | Matriz e suporte real a validar na Fase 4. |
| Boost | Pressão do turbo representada no instrumento correspondente. | Origem, cálculo, referência e unidade dependem da especificação. |
| Coolant | Líquido de arrefecimento; sua temperatura pertence ao contexto de saúde. | Excluído de Driver Intent. |
| Scheduler adaptativo | Organização das consultas conforme necessidade e contexto. | Não significa frequência única para todas as métricas. |
| Histórico regular | Logs consultáveis dos últimos 10 dias. | Resolução e regras de corte ainda precisam ser detalhadas. |
| Ocorrência excepcional | Caso preservado além da janela regular, com contexto consultável. | Critérios de classificação e exclusão ainda não definidos. |
| Snapshot | Termo documental para registro de contexto de uma ocorrência. | Não fixa formato nem duração de buffer. |
| Provider | Nome previsto para uma fronteira de fornecimento de dados/estado. | Contrato técnico será desenvolvido na Fase 2. |
| Repository | Nome previsto para acesso organizado aos dados. | Não seleciona banco ou biblioteca. |
| EventBus | Tema de documentação da comunicação por eventos. | Não equivale à escolha de uma implementação. |
| ADR | Registro de decisão arquitetural. | Uma proposta de ADR não é uma decisão aceita. |
| Pendência | Escolha ou validação que falta. | Não pode ser implementada como escolha aprovada. |

## Uso consistente

“Sem conta-giros na Home” não significa “sem RPM no sistema”. “Persistente” não determina armazenamento em nuvem. “Compartilhar com IA” não aprova envio automático de dados nem exige um LLM embarcado. “Documentação revisada” não significa “software testado”.

## Referências

[DECISIONS.md](../../DECISIONS.md) · [Requisitos](04_FunctionalRequirements.md)
