> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Health Engine

## Entrada

Métricas normalizadas, qualidade, contexto de viagem, regras e baseline histórico quando houver dados suficientes.

## Saída

`HealthState` por domínio e eventos com evidência. Campos mínimos: severidade, confiança, explicação humana, métricas relevantes, tendência e timestamp.

## Não responsabilidades

Não calcula Driver Intent, não define cor da Home, não anuncia diagnóstico definitivo e não dispara notificação sem uma regra de severidade.

## Aceitação

Uma leitura isolada sem contexto não pode gerar recomendação forte. Estado stale ou desconhecido deve ter semântica explícita, e um alerta deve produzir snapshot somente conforme a política de persistência.
