---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Modelo de navegação interna

## Áreas

Home/música, desempenho, economia, navegação, configurações e saúde/diagnóstico são destinos separados (DEC-012). O menu rápido da Home deve alcançá-los sem exigir leitura longa.

```mermaid
flowchart LR
  H[Home] --> P[Desempenho]
  H --> E[Economia]
  H --> N[Navegação]
  H --> S[Saúde]
  H --> C[Configurações]
  P --> H
  E --> H
  S --> H
  C --> H
```

O diagrama é lógico; não decide barra inferior, abas, drawer, rotas Compose ou pilha de retorno. Aplicativos externos de navegação devem oferecer retorno coerente quando o Android permitir, mas não pertencem à pilha interna.

## Regras

- Preservar estado de sessão ao trocar de tela sem manter trabalho visual desnecessário.
- Abrir diagnóstico eleva demanda; sair reduz conforme contrato.
- Retorno nunca fabrica estado de mídia/OBD.
- Alertas sérios podem levar a Health, não mudar destino silenciosamente.

## Referências
[Composição](../07-Design-System/Composition.md) · [Lifecycle](../03-Android/Lifecycle.md) · [OPEN-016–017](../../TODO_ARCHITECTURE.md)
