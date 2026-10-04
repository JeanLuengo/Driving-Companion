> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Persistência

- Ring buffer em memória mantém telemetria recente para contextualizar eventos.
- Apenas eventos e resumos de viagem são persistidos por padrão.
- `WARNING` persiste contexto reduzido; `CRITICAL` persiste snapshot completo configurável.
- Histórico normal tem TTL/cota; eventos preservados seguem política explícita de retenção.
- Exports compartilham um snapshot legível e pequeno, nunca um dump implícito de todo o histórico.

O esquema, retenção, criptografia e estratégia de backup ainda precisam de ADR após os requisitos de privacidade serem definidos.
