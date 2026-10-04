> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Princípios de UX

## Mapeamento visual

| Informação | Canal visual primário |
| --- | --- |
| Frequência musical | Altura das barras do espectro |
| Driver Intent | Paleta/gradiente do modo de direção |
| Intensidade de condução | Glow e brilho, dentro de limites de distração |
| RPM | Shift lights / Energy Bar dedicada |
| Boost | Gauge próprio |
| Saúde | Gauges, status e alertas; nunca a paleta de intenção |
| Navegação | Tela de navegação dedicada |

## Regras

- Não usar pop-ups na condução normal.
- Não usar texto para estados que já podem ser mostrados pelo canal visual correto.
- Não usar flashing exceto shift lights e alertas realmente críticos.
- Movimento deve indicar mudança de estado; não usar loops decorativos. O visualizador musical é a única atualização contínua prevista.
- A tela de diagnóstico pode ser densa, mas deve traduzir cada métrica para linguagem humana antes de oferecer o valor bruto.
