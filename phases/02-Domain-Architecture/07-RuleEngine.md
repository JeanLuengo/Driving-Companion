> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Rule Engine
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Rule Engine

Rule Engine avalia métricas normalizadas, contexto, duração e tendência para produzir eventos determinísticos. Ele não consulta OBD, não desenha UI e não notifica diretamente.

Uma regra possui identificador, versão, condição, janela temporal, severidade, explicação, evidência a capturar e ação sugerida. O evento resultante é imutável e rastreável.

```mermaid
flowchart LR
  M[Metrics + context] --> R[Rule]
  R --> E[RuleEvent]
  E --> S[Snapshot request]
  E --> N[Notification policy]
  E --> H[History]
```

Regras iniciais podem estar em código tipado, desde que o modelo não acople condição a widget e permita versionamento/teste. Linguagem YAML pública não é requisito da fase.
