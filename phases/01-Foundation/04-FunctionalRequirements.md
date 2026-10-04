> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Functional Requirements
phase: 01-foundation
status: approved
version: 0.1
---

# Requisitos funcionais

- **FR-001 Sessão:** iniciar, degradar e encerrar uma sessão de direção, expondo estado de cada capacidade.
- **FR-002 OBD:** conectar adaptador suportado, solicitar PIDs por scheduler e normalizar valor/unidade/qualidade/timestamp.
- **FR-003 Mídia:** ler MediaSession compatível e controlar ações disponíveis sem acoplar a Spotify.
- **FR-004 Home:** apresentar espectro musical dominante e instrumentos complementares apenas quando suportados.
- **FR-005 Intenção:** publicar `DriverIntent` normalizado a partir de sinais de demanda de condução.
- **FR-006 Saúde:** apresentar condição, tendência, contexto e evidência; permitir consulta a valores brutos.
- **FR-007 Eventos:** avaliar regras, emitir severidade e capturar snapshots conforme política.
- **FR-008 Histórico:** manter timeline e retenção limitada de eventos/resumos.
- **FR-009 Navegação:** abrir provedores de mapa por intent na primeira fase.

Todo requisito de implementação posterior deve referenciar um identificador desta lista ou um adendo aprovado.
