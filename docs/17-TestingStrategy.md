> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Estratégia de testes

## Pirâmide

- **Unitários:** normalização, scheduler, Driver Intent, regras, conversão de unidades e tokens de tema.
- **Contratos:** providers, StateFlows, eventos e persistência de snapshots.
- **Integração:** parser ELM327, timeout/reconexão, MediaSession e ciclo de sessão Android.
- **Instrumentados:** Compose, lifecycle, permissões, tela em segundo plano e recuperação de processo.
- **Em veículo:** matriz de PIDs, latência do adaptador, perda de conexão e comparação com ferramentas de referência.

## Casos obrigatórios

Dados stale, PID desconhecido, resposta malformada, leitura fora de faixa, perda de Bluetooth, reinício de processo, mídia pausada, sem FFT, mudança brusca de Driver Intent e eventos concorrentes.

## Critério

Nenhuma regra de saúde ou fórmula de intenção é aceita sem testes de borda, unidade, dados ausentes e comportamento temporal.
