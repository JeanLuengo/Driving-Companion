> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
phase: 02-domain-architecture
status: complete
version: 0.1
depends_on: ../01-Foundation
---

# Fase 02 — Arquitetura de domínios

Esta fase define como o Driving Companion adquire, normaliza, interpreta, apresenta e persiste dados. Ela não implementa código nem resolve pendências de calibração por veículo.

| # | Documento | Papel |
| --- | --- | --- |
| 00 | Pipeline | Fronteiras e fluxo completo de dados |
| 01 | OBD Acquisition | Transporte, protocolo e scheduler |
| 02 | Metric Model | Qualidade, unidade, timestamp e staleness |
| 03 | Driver Intent | Domínio da demanda do motorista |
| 04 | Health | Domínio de condição mecânica/elétrica |
| 05 | Audio | Mídia e espectro musical |
| 06 | Theme | Tokens visuais e transições |
| 07 | Rule Engine | Regras, eventos e evidências |
| 08 | Persistence | Ring buffer, snapshots e retenção |
| 09 | Navigation | Integração por intent e estados |
| 10 | Alerts & Coach | Notificações, diagnóstico e feedback |
| 11 | Performance | Orçamentos e observabilidade do app |

## Critério de saída

Cada implementação da Fase 03 deve referenciar um documento desta fase e sua spec em `../../specs/`. Pesos de Driver Intent, limites de Health, PIDs reais e retenção definitiva continuam em `../../TODO_ARCHITECTURE.md` até validação.
