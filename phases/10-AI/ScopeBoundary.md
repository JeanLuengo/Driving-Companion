---
phase: 10
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Limite de escopo de IA

## Decidido

Uma ocorrência excepcional deve poder ser revisada e ter seu contexto compartilhado com mecânico ou uma IA para análise posterior (DEC-028). Isso define uma exportação controlada pelo usuário, não uma engine de IA dentro do aplicativo.

## Não decidido

- provedor, modelo, API ou execução local/remota;
- envio automático ou contínuo de telemetria;
- chat dentro do aplicativo;
- diagnóstico, recomendação ou ação automática por IA;
- armazenamento em nuvem, conta, custo ou retenção externa;
- uso de conteúdo de áudio, localização ou dados pessoais.

Engines de Intent, Health, regras e Coach permanecem determinísticas/contratuais na documentação atual. Uma futura proposta de IA precisa de decisão explícita e não pode substituir qualidade OBD ou evidência mecânica.

## Referências
[Exportação](../06-Persistence/ExportAndSharing.md) · [OPEN-019](../../TODO_ARCHITECTURE.md)
