> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Nonfunctional Requirements
phase: 01-foundation
status: approved
version: 0.1
---

# Requisitos não funcionais

- **NFR-001 Segurança cognitiva:** não usar pop-ups ou animações decorativas no fluxo de direção.
- **NFR-002 Degradação:** PID, mídia ou espectro indisponível gera estado honesto; nunca valor aproximado sem indicação.
- **NFR-003 Eficiência:** módulos inativos devem estar cancelados ou dormentes; sem coleta contínua de métricas lentas.
- **NFR-004 Resiliência:** perda parcial de Bluetooth/OBD não encerra as demais capacidades saudáveis.
- **NFR-005 Privacidade:** telemetria permanece local por padrão; exportação de evento requer ação explícita.
- **NFR-006 Rastreabilidade:** alerta, snapshot e recomendação apontam para regra, evidência e versão.
- **NFR-007 Testabilidade:** lógica de domínio e plataforma precisam de interfaces substituíveis e testes temporais/de borda.

Os orçamentos específicos estão em `../../docs/14-PerformanceBudget.md`.
