> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — DriverIntentProvider

## Entrada

StateFlows de throttle, load, MAP/boost, RPM e aceleração, todos com timestamp e qualidade.

## Saída

`StateFlow<DriverIntent>` com valor normalizado, confiança e motivo resumido para telemetria de depuração.

## Regras

- não consome oil, coolant, bateria, DTC ou áudio;
- trata dado ausente e stale de forma explícita;
- aplica smoothing/histerese configurável;
- publica somente quando a saída mudar materialmente ou se tornar stale.

Pesos e limiares não são implementados até decisão registrada em `TODO_ARCHITECTURE.md`.
