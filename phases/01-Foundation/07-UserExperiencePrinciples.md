> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: User Experience Principles
phase: 01-foundation
status: approved
version: 0.1
---

# Princípios de experiência

| Sinal | Representação primária | Não pode controlar |
| --- | --- | --- |
| Frequência musical | altura das barras | paleta de Health, RPM, boost |
| Driver Intent | paleta/gradiente | altura do espectro |
| Intensidade | glow/brilho | texto de diagnóstico |
| RPM | shift lights | espectro musical |
| Boost | gauge dedicado | significado do espectro |
| Health | gauges/eventos/alertas | estética de intenção |

## Regras operacionais

- Não duplicar velocímetro na Home.
- Não alternar cor abruptamente quando uma interpolação comunica melhor a transição.
- Não piscar exceto em shift lights ou alerta realmente crítico.
- Não esconder texto de severidade atrás de cor apenas.
- Não exibir dados densos fora da tela de diagnóstico.

O teste de uma tela é simples: em uma olhada curta, o motorista compreende o que mudou sem precisar decodificar vários números ou lembrar uma legenda.
