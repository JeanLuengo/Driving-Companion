> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Persistência e snapshots

## Dados persistidos

Resumos de viagem, eventos, regras que os produziram, evidências e snapshots compactos. Telemetria de alta frequência completa permanece em memória, salvo decisão explícita de evento.

## Snapshot mínimo

Timestamp, veículo/perfil, métricas relevantes, qualidade, estado de sessão, severidade, regra e janela temporal contextual. Campos exatos dependem da disponibilidade de PID.

## Aceitação

- retenção/cota remove histórico normal de forma previsível;
- eventos preservados permanecem consultáveis;
- exportação exige ação explícita do usuário;
- falha de escrita não derruba sessão de direção nem bloqueia UI.
