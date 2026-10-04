> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Requisitos funcionais

- **FR-001:** ativar e encerrar sessão de direção a partir de estados de conectividade validados.
- **FR-002:** conectar a adaptador OBD suportado e expor qualidade/estado da conexão.
- **FR-003:** agendar PIDs por prioridade e adaptar frequências a eventos de carga.
- **FR-004:** apresentar Home musical com espectro de frequências preservado e controles de mídia compatíveis.
- **FR-005:** apresentar instrumentos apenas quando suas métricas e qualidade forem disponíveis.
- **FR-006:** calcular e publicar `DriverIntent` sem usar métricas de saúde como entrada.
- **FR-007:** apresentar saúde, tendências, eventos, valores traduzidos e valores brutos sob demanda.
- **FR-008:** gerar snapshots contextualizados para eventos de warning/critical.
- **FR-009:** manter timeline e retenção limitada de viagens/eventos.
- **FR-010:** encaminhar para apps de navegação por intent e retornar ao Companion.
