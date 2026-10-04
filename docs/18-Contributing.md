> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Contribuição e governança

## Mudanças de código

Todo PR referencia um requisito, spec ou ADR. Mudanças de UI declaram qual informação está sendo comunicada e por qual canal visual. Mudanças de polling, CPU, memória, persistência ou permissões declaram seu custo e benefício.

## Mudanças de decisão

Uma alteração em princípio, stack, fronteira de domínio ou política de dados exige ADR. Uma ambiguidade não autoriza uma decisão silenciosa; deve entrar em `TODO_ARCHITECTURE.md` até ser resolvida.

## Revisão

Revisar primeiro correção e segurança; depois aderência a Constitution/DECISIONS; por fim, desempenho, testes e legibilidade. Não aceitar “melhorias” que ampliem escopo sem requisito ou decisão documentada.
