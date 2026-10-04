> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Health Engine

Health Engine interpreta condição e tendência do veículo; não decide se a UI deve parecer esportiva.

## Entradas candidatas

Óleo, coolant, bateria, DTCs, misfire, fuel trims, pressão de combustível e contexto de viagem. O modelo deve diferenciar limite absoluto, tendência histórica e contexto operacional.

## Saídas

- Estado por domínio: `GOOD`, `ATTENTION`, `WARNING`, `CRITICAL`, `UNKNOWN`.
- Eventos contextualizados, por exemplo: “óleo acima da média desta viagem” em vez de apenas “98 °C”.
- Dados brutos acessíveis na tela de diagnóstico.

Health Score é futuro até que subscores, limites e incerteza sejam definidos. O produto não deve se apresentar como ferramenta de diagnóstico profissional.
