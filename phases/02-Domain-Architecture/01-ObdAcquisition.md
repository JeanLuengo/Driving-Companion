> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: OBD Acquisition
phase: 02-domain-architecture
status: approved-with-validation
version: 0.1
---

# Aquisição OBD

O adaptador ELM327 é transporte e intérprete de comandos OBD; não transmite uma telemetria completa espontaneamente. O aplicativo solicita PIDs, recebe respostas, mede a qualidade do enlace e normaliza o resultado.

## Scheduler adaptativo

| Classe | Métricas típicas | Política |
| --- | --- | --- |
| Fast | RPM, throttle, MAP/boost, engine load | atualização para estados visuais e intenção |
| Medium | óleo, coolant, bateria | atualização moderada e intensificada sob trigger |
| Slow | trims, lambda, ignição, pressão de combustível | investigação periódica ou sob contexto |
| On demand | DTC, VIN, readiness, freeze frame | diagnóstico, conexão ou evento |

O scheduler serializa comandos, mede latência/timeout e reduz demanda sob degradação. Não há taxa universal: o plano é limitado por adaptador, ECU, veículo e conexão medidos.
