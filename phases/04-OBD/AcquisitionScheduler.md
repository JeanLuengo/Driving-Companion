---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Scheduler de aquisição adaptativa

## Objetivo

Aplicar DEC-024 e DEC-025 sem definir uma frequência universal. O scheduler responde à demanda, à capacidade medida e à qualidade da conexão; não é um loop fixo que consulta tudo continuamente.

## Classes de demanda

| Demanda | Quando existe | Regra |
| --- | --- | --- |
| essencial de sessão | sessão ativa e sinal comprovado necessário para experiência atual | priorizar somente o conjunto mínimo que será consumido |
| contextual | condição relevante, se o sinal/critério forem definidos | elevar investigação de forma temporária e mensurável |
| diagnóstico | tela de diagnóstico aberta | solicitar a visão mais completa que o perfil suportar |
| manutenção | nenhuma sessão ativa | não realizar investigação diagnóstica contínua |

Os nomes de métricas por classe, a ordem, as taxas, os limites de atraso, os gatilhos contextuais e a política de redução são OPEN-007. A palavra “adaptativa” não permite que a implementação invente um limiar de carga ou uma cadência.

## Ciclo de decisão

```mermaid
flowchart TD
  A[estado da sessão] --> B[demanda atual]
  B --> C[capacidade comprovada do perfil]
  C --> D[plano limitado de consultas]
  D --> E[resposta + latência + falha]
  E --> F{qualidade suficiente?}
  F -->|sim| G[publicar métrica qualificada]
  F -->|não| H[marcar limitada/obsoleta e reduzir ou encerrar]
  G --> B
  H --> B
```

Uma consulta por vez ou uma estratégia concorrente não é decidida por este diagrama. A escolha deve respeitar a capacidade comprovada do transporte e produzir logs suficientes para a avaliação.

## Proteções

1. Cancelar demanda de diagnóstico quando a tela sair, salvo decisão de produto posterior.
2. Não empilhar tentativas se o transporte já estiver falhando.
3. Não promover sinal `nãoTestado` à classe essencial.
4. Não usar óleo/coolant para compor Driver Intent (DEC-021), mesmo que estejam disponíveis.
5. Persistir ocorrência excepcional conforme DEC-028, mas não usar persistência como razão para coleta intensa.

## Evidência para aprovação futura

Para cada demanda, medir taxa efetiva, latência, timeout, erros, impacto em bateria/CPU e idade das métricas. A Fase 9 define orçamento somente depois dessa medição; a Fase 5 pode definir consumidores de domínio somente depois que entradas e qualidade forem aceitas.

## Referências

[Qualidade dos dados](DataQuality.md) · [Reconexão](Reconnection.md) · [Power management da Fase 3](../03-Android/PowerManagement.md) · [OPEN-007, OPEN-018](../../TODO_ARCHITECTURE.md)
