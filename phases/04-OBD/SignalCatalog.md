---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Catálogo de sinais

## Objetivo

Manter o que o produto deseja mostrar separado do que uma sessão OBD comprovou. Este documento não enumera PIDs nem promete métricas; o mapa de PIDs, unidades de origem e conversões só pode ser preenchido para um perfil testado.

## Sinais de produto e condição de disponibilidade

| Área | Sinal/necessidade | Decisão de produto | Disponibilidade atual |
| --- | --- | --- | --- |
| Home | pressão do turbo | manômetro desejado (DEC-011) | não confirmada |
| Home | temperatura do óleo | manômetro desejado (DEC-011) | não confirmada |
| Home | tensão da bateria | manômetro desejado (DEC-011) | não confirmada |
| Desempenho/economia | telemetria detalhada útil | área separada (DEC-012) | catálogo pendente |
| Health/diagnóstico | métricas que sustentem explicações | score, atenção e tradução (DEC-022) | catálogo pendente |
| Driver Intent | sinais de exigência permitidos | separado de Health; sem óleo/coolant (DEC-021) | fórmula e entradas pendentes |
| Coach/alerta | contexto mensurável de hábitos/situações | avisos baseados em métricas adquiridas (DEC-023) | critérios e sinais pendentes |

O painel original continua a fonte primária de leitura do motorista (DEC-003). Um sinal OBD ausente não deve incentivar o produto a duplicar visualmente instrumentos críticos com valor estimado.

## Registro de um sinal validado

Cada entrada posterior da matriz deve conter:

| Campo | Por que existe |
| --- | --- |
| nome semântico | separar o conceito de uma consulta específica |
| origem e forma de obtenção | permitir reproduzir o ensaio sem assumir universalidade |
| unidade original e unidade exibida | evitar conversão silenciosa |
| condição de teste | separar motor, ignição, carga e sessão |
| amostras e tempo | demonstrar repetição e idade |
| faixa/consistência observada | apontar leitura implausível sem prescrever limiar mecânico |
| qualidade e falhas | permitir UI/engine explicar a confiança |
| perfil ao qual se aplica | impedir generalização entre carros/adaptadores |

## Regras de apresentação antes da validação

- Não usar `0`, “normal” ou ponteiro em repouso como substituto de desconhecido.
- Não calcular boost, temperatura de óleo ou tensão a partir de outro sinal sem decisão e documentação explícitas.
- Não misturar diagnóstico de Health com a Energy Bar; o último é governado por Driver Intent e aparência (DEC-016–018).
- Não vender uma leitura como diagnóstico mecânico; Health deve explicar limites e dados disponíveis (DEC-022).

## Referências

[Capacidade do adaptador](AdapterCapability.md) · [Qualidade dos dados](DataQuality.md) · [Requisitos funcionais](../01-Product-DNA/04_FunctionalRequirements.md) · [OPEN-006, OPEN-008–011](../../TODO_ARCHITECTURE.md)
