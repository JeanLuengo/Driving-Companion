---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Configurações

## Objetivo

Concentrar tarefas deliberadas de configuração fora da direção: telefone/perfil, rádio/OBD, permissões, mídia, navegação, alertas, dados e diagnóstico técnico do aplicativo.

| Grupo | Conteúdo permitido |
| --- | --- |
| dispositivos | selecionar/testar OBD e mostrar estado independente do rádio |
| permissões | explicar estado e abrir fluxo legítimo de consentimento |
| mídia | testar capacidades reais de metadados/comando/espectro |
| navegação | escolher provedor quando a decisão existir |
| alertas | habilitar/controle após política OPEN-012 |
| dados | consultar retenção, exportação e exclusão conforme Fase 6 |

A tela não pede todas as permissões ao abrir, não promete que associação garante conexão e não converte preferências futuras em decisões. Ações destrutivas de exclusão precisam confirmação e escopo explícitos.

## Aceitação

Permissão negada é estado recuperável; teste de dispositivo produz resultado explicável; nenhum segredo/identificador pessoal desnecessário aparece em logs compartilháveis.

## Referências
[Permissões Android](../03-Android/Permissions.md) · [Protocolo OBD](../04-OBD/ValidationProtocol.md) · [Governança](../06-Persistence/DataGovernance.md)
