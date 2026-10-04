---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Repository e modelo de acesso a dados

## Objetivo

O Repository é a fronteira lógica entre fontes de dados e consumidores de domínio. Seu papel é oferecer estado coerente e qualificado sem expor transporte Bluetooth, detalhes de player ou formato de armazenamento.

Não é uma decisão de usar a biblioteca Android Room, SQLite direto, SQLDelight ou outro mecanismo.

## Fontes previstas

| Fonte | Dados | Consumidores principais | Limite |
| --- | --- | --- | --- |
| OBD-II Bluetooth | leituras de veículo | Metrics, Intent, Health, regras | suporte real ainda desconhecido |
| Plataforma de mídia | metadados, comandos, espectro quando disponível | Audio, UI | compatibilidade pendente |
| Plataforma Android | conexão, permissões, estado de capacidades | Session, UI | validação na Fase 3 |
| Histórico local | logs regulares e ocorrências | History, diagnóstico | tecnologia e esquema pendentes |
| Intenção do usuário | comandos de interface | orquestração | não é fonte de métrica |

## Requisitos do contrato

1. Expor qualidade e instante junto a dados observados.
2. Separar leituras atuais de registros históricos.
3. Tornar falha de fonte distinguível de valor válido.
4. Permitir substituição por fonte falsa em testes.
5. Não persistir automaticamente toda leitura só porque ela chegou.
6. Preservar a distinção entre os 10 dias regulares e ocorrências excepcionais.
7. Não misturar políticas de UI com transporte.

## Modelo conceitual

```mermaid
flowchart LR
  SOURCE[Fontes] --> ADAPTER[Adaptadores de fonte]
  ADAPTER --> REPO[Repository lógico]
  REPO --> CURRENT[Estados atuais]
  REPO --> HISTORY[Registros históricos]
  CURRENT --> DOMAIN[Domínios]
  HISTORY --> HISTORYUI[Consulta / exportação]
```

“Adaptador”, “Repository” e “registro” são funções do desenho. A organização em pacotes, módulos e classes depende da decisão de implementação.

## Operações conceituais

| Operação | Resultado | Regra |
| --- | --- | --- |
| observar estado atual | valor qualificado ou indisponibilidade | não inicia conexão ocultamente |
| solicitar investigação | mudança de demanda | encaminha à orquestração |
| consultar período regular | registros na janela de 10 dias | corte detalhado na Fase 6 |
| consultar ocorrência | contexto preservado | não depende de ainda existir no período regular |
| preparar compartilhamento | representação explícita para usuário | não envia dados automaticamente |

## Pendências

Esquema, serialização, criptografia, retenção detalhada, buffer, compressão, backup, exportação e privacidade operacional pertencem à Fase 6. Este documento impede que uma escolha de banco seja assumida antes dela.

## Referências

[Data Flow](DataFlow.md) · [Histórico em DEC-027/028](../../DECISIONS.md) · [OPEN-013–015](../../TODO_ARCHITECTURE.md)
