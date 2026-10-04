---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Comunicação entre módulos

## Regra de dependência

As dependências seguem o sentido de dados e intenções de produto. Comunicação direta entre superfícies visuais e infraestrutura é proibida no desenho de referência.

```mermaid
flowchart TB
  UI[UI] -->|intenção de usuário| ORCH[Orquestração]
  ORCH --> ACQ[Aquisição]
  ACQ --> MET[Estado de métricas]
  MET --> DOM[Domínios: Intent e Health]
  DOM --> VIS[Estado visual / insights]
  VIS --> UI
  MET --> RULE[Regras]
  DOM --> RULE
  RULE --> HIST[Histórico]
  HIST --> UI
```

## Tipos de mensagem conceituais

| Tipo | Emissor | Consumidor | Exemplo de conteúdo | Persistente? |
| --- | --- | --- | --- | --- |
| capacidade | plataforma/sessão | UI/orquestração | OBD disponível ou não | não definido |
| leitura | aquisição | métricas | valor qualificado | depende da política |
| estado de domínio | Intent, Health, Áudio | UI, regras | estado atual e qualidade | não por padrão |
| intenção de usuário | UI | orquestração | abrir diagnóstico | não |
| ocorrência candidata | regras | histórico/notificações | contexto e severidade | política pendente |
| registro histórico | histórico | UI/exportação | log regular ou excepcional | sim, conforme DEC-027/028 |

“Evento” é uma categoria conceitual. Não seleciona EventBus, SharedFlow, callback, fila ou banco como mecanismo.

## Proibições

- UI não publica leitura OBD falsificada para testar a tela em produção.
- Tema não recebe oil/coolant como entrada para mudar intenção.
- Histórico não redefine severidade ou recalcula Health.
- Regras não comandam a interface a alterar amplitude do espectro.
- Aquisição não escolhe textos de Coach.
- Um consumidor não pode assumir que toda mensagem chegou; qualidade e estado devem ser tratados.

## Proposta a avaliar

Um fluxo unidirecional de estado e intenções é compatível com Compose, mas não está aprovado como detalhe de implementação. A Fase 2 registra a proposta porque reduz acoplamento; a escolha do mecanismo concreto deve ser documentada como proposta e só ser promovida por decisão posterior.

## Critérios de revisão

A remoção de OBD não quebra áudio. Uma nova métrica pode alcançar Health sem alterar UI diretamente. A tela de diagnóstico pode elevar a demanda do Scheduler sem conhecer PIDs. Uma falha de mídia não redefine a sessão de telemetria.

## Referências

[Providers](Providers.md) · [EventBus](EventBus.md) · [Dependency Graph](DependencyGraph.md)
