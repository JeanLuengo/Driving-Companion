---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Tela de navegação

## Objetivo

Disponibilizar Google Maps/Waze na experiência do telefone principal (DEC-006/012) sem assumir mapa incorporado, provedor padrão ou abertura automática.

| Situação | Resposta |
| --- | --- |
| provedor configurado e disponível | oferecer abertura explícita |
| múltiplos provedores disponíveis | usar preferência futura ou seleção consciente |
| provedor ausente | orientar instalação/configuração sem bloquear app |
| abertura recusada/falhou | informar resultado e manter retorno ao app |

Destino, busca, rota, incorporação, deep link, compartilhamento de dados e comportamento de retorno não estão decididos (OPEN-016). A tela não recebe telemetria OBD para enviar a terceiros e não inicia navegação ao detectar rádio sem capacidade Android comprovada.

## Aceitação

Cada ação informa sucesso/indisponibilidade; ausência de Maps/Waze não derruba a sessão; nenhum dado de veículo é compartilhado implicitamente.

## Referências
[Ações externas](../05-Engines/ExternalActions.md) · [Background Android](../03-Android/BackgroundTasks.md) · [OPEN-016](../../TODO_ARCHITECTURE.md)
