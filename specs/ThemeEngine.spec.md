> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Theme Engine

## Entrada

`DriverIntent`, estado de áudio, modo de tela, preferência do usuário e alertas com prioridade explícita.

## Saída

`ThemeState` com tokens semânticos: paleta, gradiente, glow, brilho e shift lights.

## Aceitação

- tema não consulta PIDs;
- transições são interpoladas, canceláveis e não acumulam animações;
- saúde não é reinterpretada como intensidade/energia;
- componentes usam tokens, não valores de cor codificados localmente.
