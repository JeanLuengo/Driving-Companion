> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: UI System
phase: 01-foundation
status: approved
version: 0.1
---

# Sistema visual

## Superfícies

Home é musical e baixa densidade. Performance aprofunda instrumentos quando desejado. Health e Timeline são superfícies de investigação, com densidade maior e linguagem humana. Navegação é delegada por intent no início. Configurações não fazem parte do fluxo de uma olhada.

## Composição

O `ThemeState` entrega tokens de paleta, gradiente, contraste, glow e shift lights. Widgets consomem tokens, jamais fórmulas de sensor. O espectro tem barras verticais ordenadas por frequência; a música define amplitude e o tema define aparência. Boost, óleo e bateria vivem em instrumentos próprios abaixo da Home quando suportados.

## Critérios de aceitação

Sem música, o visualizador para; sem FFT, a tela segue funcional; sem OBD, a música não quebra; alerta crítico permanece explícito; mudança de estado anima e então para. A UI não pode produzir loops invisíveis de CPU ou uma composição que pareça outro cluster OEM.
