---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Engine de Driver Intent

## Objetivo

Expressar quanto o motorista está exigindo do carro no momento (DEC-021). Não é velocidade, nota de segurança, saúde do veículo, diagnóstico mecânico ou volume da música.

## Contrato conceitual

```mermaid
flowchart LR
  Q[métricas qualificadas permitidas] --> I[Driver Intent]
  I --> E[Energy Bar]
  I --> T[Theme Engine]
  E --> UI[Home]
  T --> UI
```

| Entrada | Regra atual |
| --- | --- |
| métrica de exigência comprovada no perfil OBD | pode ser candidata depois de qualidade e fórmula aprovadas |
| óleo | proibida como entrada de Intent |
| coolant | proibido como entrada de Intent |
| estado de Health/alerta | não compõe intenção |
| áudio/espectro | não compõe intenção |
| velocidade/RPM | não decididos como entrada; Home não os mostra por DEC-009 |

## Saída mínima

A saída deve carregar intensidade abstrata, instante, confiança/qualidade e motivo de limitação. Nome do tipo, escala, pesos, suavização, histerese, janela temporal e regra de transição são OPEN-009. Uma escala visual azul→verde→amarelo→vermelho é decidida (DEC-017), mas isso não decide valores de corte.

## Invariantes

- Uma falha de OBD não vira intenção baixa.
- Óleo/coolant não elevam intenção mesmo quando altos; Health pode tratá-los separadamente.
- Intent não muda altura/amplitude do espectro (DEC-015–016).
- Intent gera linguagem visual; não é alerta de segurança nem diagnóstico.

## Casos de teste de domínio

| Caso | Esperado |
| --- | --- |
| todas as entradas ausentes | saída limitada/desconhecida, sem valor inventado |
| óleo/coolant variam com outras entradas constantes | saída de Intent não muda por causa deles |
| áudio muda com intenção constante | espectro muda pelo áudio; Intent não muda |
| entrada perde validade | confiança/estado muda conforme contrato futuro, não mantém certeza silenciosa |

## Referências

[Catálogo de sinais OBD](../04-OBD/SignalCatalog.md) · [Theme Engine](ThemeEngine.md) · [OPEN-008–009](../../TODO_ARCHITECTURE.md)
