> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Requisitos não funcionais

- **NFR-001:** nenhuma tela depende de dados contínuos que não sejam essenciais para ela.
- **NFR-002:** widgets devem degradar sem valores falsos em caso de PID indisponível, timeout ou conexão perdida.
- **NFR-003:** alertas precisam declarar severidade e confiança; não devem afirmar diagnóstico definitivo sem base suficiente.
- **NFR-004:** o aplicativo deve encerrar jobs e conexões quando a sessão de direção terminar.
- **NFR-005:** dados de telemetria permanecem locais por padrão; compartilhamento de snapshot é ação explícita do usuário.
- **NFR-006:** cada módulo deve respeitar o orçamento em `14-PerformanceBudget.md`.
- **NFR-007:** o comportamento deve permanecer legível em tela pequena, luz noturna e conectividade intermitente.
