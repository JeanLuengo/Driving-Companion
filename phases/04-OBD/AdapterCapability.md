---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Capacidade do adaptador e do veículo

## Objetivo

Criar a evidência mínima que separa capacidade declarada, observada e utilizável. “OBD-II Bluetooth” é a integração decidida; fabricante, modelo, firmware, perfil de transporte, ECU e sinais realmente respondidos não foram informados.

## Registro de perfil a preencher

| Campo | Evidência exigida | Estado atual |
| --- | --- | --- |
| telefone e versão Android | identificação do aparelho de teste | pendente — OPEN-003 |
| veículo, ano e motorização | identificação fornecida/verificada | pendente |
| adaptador, firmware e origem | etiqueta, tela do fornecedor ou consulta do adaptador | pendente — OPEN-006 |
| forma de pareamento/conexão | ensaio reproduzível | pendente |
| coexistência rádio + OBD | sessão real com áudio no rádio e transporte OBD | pendente |
| resposta por sinal | log com instante, pedido, resposta e resultado | pendente |
| latência, timeout e falhas | amostra medida no mesmo cenário | pendente — OPEN-007 |

Um perfil deve conter versão do aplicativo de ensaio e condições relevantes (motor desligado/ligado, rota de áudio, tela de diagnóstico aberta). Não registrar identificadores pessoais desnecessários em artefatos compartilháveis.

## Estados por sinal

| Estado | Significado |
| --- | --- |
| `nãoTestado` | ainda não houve ensaio válido nesse perfil |
| `respondido` | houve resposta, ainda sem validar semântica e estabilidade |
| `válido` | unidade, faixa, repetição e contexto foram aceitos para aquele perfil |
| `intermitente` | resposta ocorre, mas falha ou envelhece além do limite a definir |
| `nãoSuportado` | ensaio reproduzível demonstrou indisponibilidade naquele perfil |
| `inconclusivo` | há falha de transporte/configuração que impede classificar o sinal |

`nãoSuportado` é uma afirmação por perfil, não uma regra universal para todos os veículos. `respondido` não autoriza usá-lo em Health, alertas ou instrumentos sem validar unidade e qualidade.

## Princípio de compatibilidade

O catálogo efetivo da sessão é a interseção entre: adaptador conectado, ECU/veículo, condição de operação, permissão Android, transporte estável e sinal qualificado. Um marketing do adaptador ou uma lista genérica da internet não substitui esta interseção medida.

## Saídas para as fases seguintes

O perfil aprovado alimenta a Fase 5 (entradas que podem ser consideradas por engines), Fase 6 (contexto a persistir) e Fase 8 (como explicar indisponibilidade). Ele não decide sozinho fórmula, limiar, alerta ou retenção.

## Referências

[Protocolo de validação](ValidationProtocol.md) · [Catálogo de sinais](SignalCatalog.md) · [OPEN-003, OPEN-006, OPEN-007](../../TODO_ARCHITECTURE.md)
