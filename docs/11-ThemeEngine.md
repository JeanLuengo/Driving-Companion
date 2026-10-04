> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Theme Engine

Theme Engine traduz estados de domínio em tokens visuais. Não lê PIDs, não faz diagnóstico e não escolhe frequências de polling.

Entradas: Driver Intent, estado de áudio, modo de tela, acessibilidade e alertas explicitamente autorizados. Saídas: paleta, gradiente, luminosidade, glow e estado de shift lights.

Transições devem ser suaves e canceláveis; uma mudança rápida de entrada não pode criar filas de animações. Alertas de saúde mantêm sua superfície própria para não confundirem condição mecânica com intensidade de direção.
