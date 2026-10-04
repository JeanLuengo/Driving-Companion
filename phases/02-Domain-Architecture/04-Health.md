> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Health
phase: 02-domain-architecture
status: approved-pending-rules
version: 0.1
---

# Health Engine

Health traduz condição mecânica/elétrica em estados explicáveis. Entradas candidatas: óleo, coolant, bateria, DTC, misfire, fuel trims, pressão de combustível e baseline histórico.

## Princípios

- Uma leitura isolada não é diagnóstico.
- Tendência, duração, carga, qualidade da métrica e perfil do veículo importam.
- `GOOD`, `ATTENTION`, `WARNING`, `CRITICAL` e `UNKNOWN` são estados de comunicação, não laudo profissional.
- Health controla gauges, eventos e alertas; não a paleta da Home.

Exemplo: “óleo acima da média desta viagem, sob carga alta; monitorar” é uma explicação válida. “motor com problema” não é, sem evidência definida.
