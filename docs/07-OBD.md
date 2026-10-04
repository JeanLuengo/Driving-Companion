> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# OBD e scheduler

## Frequências por classe

| Classe | Exemplos | Política |
| --- | --- | --- |
| Fast | RPM, throttle, MAP/boost, load | Prioridade para animação e Driver Intent; frequência ajustada pela capacidade do adaptador |
| Medium | coolant, bateria, óleo | Consulta moderada; aumentar temporariamente sob carga/evento |
| Slow | trims, lambda, pressão de combustível, ignição | Consulta esparsa ou por investigação |
| On demand | DTC, VIN, readiness, freeze frame | Apenas abertura de diagnóstico, conexão ou evento |

## Regras

- O scheduler deve medir timeout, staleness, taxa efetiva e custo de cada PID.
- Alta carga pode elevar temporariamente a investigação de óleo, coolant, knock e lambda quando suportados.
- Métrica indisponível é estado válido e deve ser registrada como tal.
- Boost derivado deve explicitar referência atmosférica e unidade; não assumir que todo veículo a expõe diretamente.
