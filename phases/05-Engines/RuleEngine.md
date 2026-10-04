---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Engine de regras

## Objetivo

Avaliar evidência qualificada e produzir eventos candidatos, sem desenhar a UI, chamar Bluetooth, persistir por conta própria ou enviar notificações diretamente.

```mermaid
flowchart LR
  M[métricas qualificadas] --> R[regras]
  H[Health/estado contextual] --> R
  R --> E[evento candidato + evidência]
  E --> C[Coach / UI]
  E --> P[política de persistência]
  E --> N[política de notificação]
```

## Estrutura conceitual de regra

| Campo | Necessidade |
| --- | --- |
| condição e contexto | tornar a avaliação reproduzível |
| qualidade mínima e duração | evitar decisão por dado ausente/isolado |
| severidade candidata | separar evento de entrega final |
| explicação e incerteza | permitir tradução para pessoa usuária |
| evidência a reter | apoiar Health, Coach e evento excepcional |
| versão/origem | possibilitar revisar mudança de regra |

Não há linguagem de regras, catálogo, limiar, duração, classificação de gravidade ou política de deduplicação aprovada. Uma regra não pode afirmar falha mecânica nem usar métrica não validada do perfil.

## Limites

- Eventos de Health não entram em Driver Intent.
- Eventos de áudio não alteram a amplitude do espectro.
- A decisão de notificar é posterior à avaliação e depende de OPEN-012.
- A decisão de persistir como excepcional depende de OPEN-014.
- A interface recebe evento/estado explicável, não condição opaca.

## Casos de teste de domínio

Uma regra deve ser testada com entrada válida, ausente, obsoleta, inválida, não suportada e em cada limite que for futuramente aprovado. O resultado deve conservar evidência e versão, e nunca produzir mais de uma conclusão por erro de transporte.

## Referências

[Health Engine](HealthEngine.md) · [Driver Coach](DriverCoach.md) · [Qualidade OBD](../04-OBD/DataQuality.md) · [OPEN-011–012, OPEN-014](../../TODO_ARCHITECTURE.md)
