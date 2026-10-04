# Prontidão para implementação

Status: `draft-reviewed`. Fonte: [DECISIONS](../../DECISIONS.md).

## Estado do bootstrap

O esqueleto Kotlin/Compose e uma Home com estados simulados foram criados e compilados. JDK, SDK, Gradle Wrapper e teste unitário estão operacionais. Package ID e `minSdk` são provisórios.

## Bloqueadores restantes

- aprovação do SDK/toolchain/package e licença/distribuição;
- aparelho Android de referência;
- recorte do MVP e critérios de aceite;
- política de dados mínima para o que será persistido.

## Ordem técnica proposta, não aprovada

1. ~~Esqueleto Kotlin/Compose e estados de capacidade simulados.~~ Verificado no protótipo.
2. ~~Home estática/estados limitados, preservando hierarquia.~~ Primeira versão compilada; UI em aparelho ainda pendente.
3. Adaptador OBD de ensaio e matriz real do hardware.
4. Mídia/espectro experimental por player/aparelho.
5. Engines somente após entradas/fórmulas aprovadas.
6. Persistência após corte/esquema/privacidade aprovados.

A proposta reduz risco sem redefinir o produto. O proprietário precisa aprovar o MVP e escolhas que alterem comportamento. OPEN-021 fecha quando cada fatia tiver requisitos, dependências, testes e pendências bloqueantes registradas.

## Referências
[Plano](../../DOCUMENTATION_PLAN.md) · [Pendências](../../TODO_ARCHITECTURE.md)
