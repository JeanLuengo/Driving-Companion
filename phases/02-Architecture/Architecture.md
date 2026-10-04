---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Arquitetura de referência

## Objetivo

Definir responsabilidades e fronteiras necessárias para cumprir a experiência decidida: telefone principal, rádio Bluetooth, OBD-II Bluetooth, Home musical, diagnóstico separado, monitoramento adaptativo e histórico.

Este documento não escolhe bibliotecas, banco, protocolo interno, fórmulas ou comportamento de plataforma ainda não validados.

## Princípios arquiteturais

1. A UI consome estados de produto; não consulta o adaptador OBD.
2. Aquisição, interpretação e apresentação permanecem separadas.
3. Driver Intent e Health não compartilham cálculo nem responsabilidade.
4. Áudio preserva sua própria semântica de frequência.
5. Sessão, capacidade e qualidade de dado são explícitas; ausência de sinal não pode virar valor inventado.
6. O diagnóstico completo ocorre sob demanda; aquisição regular é adaptativa.
7. Persistência cumpre 10 dias de histórico regular e preserva ocorrências excepcionais.

## Visão lógica

```mermaid
flowchart LR
  SYS[Android / rádio / permissões] --> SESSION[Orquestração da sessão]
  OBD[OBD-II Bluetooth] --> ACQ[Aquisição]
  MEDIA[Mídia] --> AUDIO[Estado de áudio]
  ACQ --> METRICS[Estados de métricas]
  METRICS --> INTENT[Driver Intent]
  METRICS --> HEALTH[Health]
  INTENT --> THEME[Estado visual]
  AUDIO --> THEME
  METRICS --> RULES[Regras e ocorrências]
  HEALTH --> RULES
  RULES --> HISTORY[Histórico e ocorrências]
  SESSION --> UI[Compose UI]
  AUDIO --> UI
  METRICS --> UI
  INTENT --> UI
  HEALTH --> UI
  THEME --> UI
  HISTORY --> UI
```

O diagrama descreve dependências lógicas, não módulos Gradle, classes ou processos.

## Fronteiras

| Fronteira | Recebe | Publica | Não pode fazer |
| --- | --- | --- | --- |
| Sessão | capacidades Android e eventos de conexão | estado de sessão/capacidades | interpretar saúde ou desenhar UI |
| Aquisição | consulta e transporte OBD | leituras brutas qualificadas | decidir tema, score ou alerta final |
| Métricas | leituras brutas | métrica normalizada com qualidade | inventar valor ausente |
| Driver Intent | sinais de exigência permitidos | estado de intenção | usar óleo/coolant |
| Health | métricas de condição | estado de saúde/insights | redefinir paleta de intenção |
| Áudio | estado de mídia/espectro disponível | estado de mídia e bandas | alterar amplitude pelo carro |
| Tema | intenção e áudio como aparência | tokens/estado visual | consultar PIDs |
| Regras | estados e contexto | ocorrência candidata | renderizar ou persistir diretamente |
| Histórico | solicitações autorizadas | registros consultáveis | alterar eventos em silêncio |
| UI | estados prontos | intenções de usuário | acoplar-se ao transporte |

## Decidido e em aberto

Kotlin e Compose são decisões. A estrutura acima é uma arquitetura de referência compatível com elas. O mecanismo concreto de estado e eventos, a forma dos contratos, o banco, a política de cache e o grafo real de dependências são propostas a detalhar nas fases seguintes.

## Critérios de revisão

- A mudança de uma métrica não exige que a UI conheça OBD.
- Óleo/coolant não alcançam Driver Intent.
- Variação de telemetria não altera a amplitude do espectro.
- Uma capacidade ausente chega à UI como estado explícito.
- Uma ocorrência excepcional pode conservar contexto sem apagar o histórico regular.

## Referências

[System Overview](SystemOverview.md) · [Fluxo de dados](DataFlow.md) · [Pendências](../../TODO_ARCHITECTURE.md)
