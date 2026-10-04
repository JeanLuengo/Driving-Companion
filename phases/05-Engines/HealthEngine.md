---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Engine de Health

## Objetivo

Transformar métricas qualificadas em score, pontos de atenção e explicações compreensíveis (DEC-022), sem se apresentar como diagnóstico profissional ou converter um valor isolado em defeito mecânico confirmado.

## Responsabilidade

| Recebe | Publica | Não faz |
| --- | --- | --- |
| métricas com qualidade, idade, perfil e contexto | estado por domínio, explicação, incerteza e evento candidato | alterar Driver Intent ou tema de condução |
| histórico quando Fase 6 autorizar | tendência contextual, se evidência existir | inventar baseline/limiar universal |
| resultado de regra aplicável | ponto de atenção/ocorrência candidata | notificar ou persistir diretamente |

O score é requisito de produto, mas seu cálculo ainda não está definido. A primeira implementação só poderá exibir score quando subscores, escala, cobertura, incerteza e reação a dados faltantes forem decididos e testados (OPEN-011).

## Contrato de explicação

Uma explicação deve responder: o que foi observado, em qual contexto/perfil, quão recente/confiável é a evidência e qual é seu limite. A linguagem deve diferenciar “dado indisponível”, “ponto de atenção” e “situação séria”; não deve afirmar causalidade mecânica sem validação.

## Estados conceituais

`desconhecido`, `dadosLimitados`, `semAtençãoConfirmada`, `atenção` e `sério` podem organizar interface e eventos. Severidade, subdomínios, score e texto final não estão decididos. Um estado de Health não altera a paleta esportiva definida por Driver Intent; alertas possuem superfície própria.

## Casos de teste de domínio

- Métrica indisponível produz estado limitado, não “saudável”.
- Leitura obsoleta traz idade/limite para a explicação.
- Variação de óleo/coolant não modifica Driver Intent.
- Mesma entrada com perfil/cenário diferente não herda conclusão histórica sem política aprovada.
- Evento candidato mantém evidência para revisão, sem disparar notificação diretamente.

## Referências

[Qualidade dos dados](../04-OBD/DataQuality.md) · [Rule Engine](RuleEngine.md) · [OPEN-008, OPEN-011–012](../../TODO_ARCHITECTURE.md)
