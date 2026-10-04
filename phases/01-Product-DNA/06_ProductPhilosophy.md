---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Filosofia do produto

## Complementar, sem disputar

A razão de existir do aplicativo não é reproduzir no celular tudo o que o painel já faz. É acrescentar música visual, instrumentos úteis e compreensão dos dados. A separação entre Home e áreas de aprofundamento conserva esse propósito.

Origem: DEC-003, DEC-007–012.

## Representar, sem distorcer

O espectro tem significado musical. Sua amplitude não pode ser usada como atalho para representar boost. A intenção de condução tem sua própria linguagem de cor, enquanto os ponteiros permitem conferir valores complementares.

Origem: DEC-011, DEC-015–018.

## Interpretar, sem confundir domínios

Maior exigência do motorista e pior condição mecânica não são equivalentes. A temperatura de óleo ou coolant não deve aumentar Driver Intent. Saúde e Coach existem para explicar o que merece atenção, em uma área apropriada e por notificações quando necessário.

Origem: DEC-021–023.

## Aprofundar quando solicitado

Uma tela limpa não exige um sistema superficial. O usuário pode abrir diagnóstico para obter uma visão mais completa. Fora desse contexto, o trabalho precisa ser proporcional à utilidade, preservando o acompanhamento essencial.

Origem: DEC-024–026.

## Economizar sem apagar a evidência

A busca por eficiência deve respeitar a memória do produto: 10 dias de logs regulares e preservação dos casos excepcionais. Otimizar resolução, compressão ou agendamento exige especificação; não equivale a eliminar o requisito de histórico.

Origem: DEC-027–028.

## Teste de coerência para novas propostas

1. Qual decisão existente sustenta a proposta?
2. Ela preserva música, legibilidade e separação das áreas?
3. Mistura saúde com intenção?
4. Introduz trabalho sem benefício claro?
5. Depende de uma capacidade ainda não demonstrada?
6. Exige uma nova decisão do proprietário?

Este roteiro é uma ferramenta editorial de revisão, não um novo algoritmo do aplicativo.

## Aplicação prática

Uma proposta de aumentar barras com o turbo contradiz DEC-015. Uma proposta de consultar diagnóstico integral o tempo inteiro contradiz DEC-024. Uma proposta de apagar toda telemetria normal e guardar somente eventos contradiz DEC-027. Uma proposta de algoritmo de score não contradiz automaticamente o produto, mas continua pendente até ser definida.

## Referências

[Constituição](00_ProjectConstitution.md) · [UX](07_UserExperiencePrinciples.md) · [DECISIONS.md](../../DECISIONS.md)
