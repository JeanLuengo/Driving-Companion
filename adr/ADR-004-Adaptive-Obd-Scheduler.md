> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# ADR-004 — Scheduler OBD adaptativo

Status: aceito.

## Decisão

PIDs são classificados por prioridade e atualizados conforme estado do veículo, capacidade observada do adaptador e demanda de consumidores.

## Consequência

O produto evita leitura indiscriminada, preserva Bluetooth/CPU/bateria e permite investigação temporária em condições relevantes. Frequências concretas não são universais; devem ser medidas no veículo e adaptador alvo.
