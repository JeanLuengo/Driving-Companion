> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — OBD Scheduler

## Responsabilidade

Converter demandas de métricas em plano de consulta que respeita capacidade do adaptador, prioridade, latência, qualidade e estado da sessão.

## Entrada

Catálogo de PIDs suportados, prioridade por consumidor, classe de frequência, estado do veículo, resultados anteriores e capacidade observada.

## Saída

Solicitações serializadas, métrica normalizada com timestamp/qualidade e telemetria do scheduler: taxa efetiva, timeout, fila, staleness e causa de replanejamento.

## Invariantes

- nunca consulta todos os PIDs na mesma frequência;
- não faz consulta on-demand em loop;
- aumenta investigação somente por política/trigger explícito;
- reduz carga ao detectar timeout, adaptador lento ou fim de sessão;
- não permite que um widget force polling global sem registrar custo.
