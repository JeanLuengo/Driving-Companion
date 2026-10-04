---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Princípios de experiência

## Hierarquia da Home

| Ordem | Grupo | Função | Origem |
| --- | --- | --- | --- |
| 1 | Energy Bar | Expressar energia de condução em componente separado. | DEC-018 |
| 2 | Espectro | Ser o protagonista musical. | DEC-007, DEC-015 |
| 3 | Mídia | Identificar música/artista e permitir pausar, voltar e pular. | DEC-010 |
| 4 | Manômetros | Ler turbo, óleo e bateria por ponteiro e número menor. | DEC-011 |
| 5 | Menu | Acessar áreas por finalidade. | DEC-008, DEC-012 |

## Canais de informação

A altura das barras pertence ao áudio. A cor acompanha intenção de condução por gradientes. O ponteiro representa a métrica do instrumento. A Energy Bar permanece separada; sua fórmula, preenchimento e critérios de eventual piscar ainda não estão especificados.

Não fixar glow ou RPM como controladores exclusivos de componentes apenas porque uma versão antiga propôs essa associação.

## Navegação e densidade

A Home não inclui velocímetro, conta-giros ou diagnóstico detalhado. Desempenho, economia, navegação, configurações e saúde têm finalidades próprias. O número exato de itens do menu, agrupamentos de telas e gestos serão definidos nas Fases 7 e 8.

## Cor e significado

O percurso aprovado é azul para repouso/baixa exigência, verde para condução suave, amarelo para maior exigência e vermelho para exigência elevada, com transições graduais. Limiares, tokens de cor, duração e curva da animação não foram decididos.

A temperatura não pode alterar intenção para “aquecer” a paleta de condução. Alertas de saúde precisam de tratamento próprio na especificação das telas, sem reclassificar saúde como desempenho.

## Atenção e notificações

A experiência não deve ser ocupada por mensagens pessoais. Isso não é uma proibição geral dos alertas do veículo. Coach pode aparecer no aplicativo ou em notificação, e situações sérias devem ser notificadas. Apresentação, frequência e controle de interrupções permanecem pendentes.

## Revisão da experiência

- Confirmar ordem e destaque dos grupos.
- Conferir ausência de velocidade/RPM na Home.
- Manter áudio constante e variar telemetria: a amplitude deve permanecer musical.
- Conferir que a leitura por ponteiro é primária.
- Verificar separação entre aprofundamento e uso cotidiano.
- Registrar estados de ausência de dado e permissões como pendências, sem preencher lacunas com animações fictícias.

Não há meta aprovada de 500 ms nem percentual fixo da tela para o espectro. Tais números exigem proposta e validação posteriores.

## Referências

[Requisitos](04_FunctionalRequirements.md) · [Qualidade](05_NonFunctionalRequirements.md) · [Pendências](../../TODO_ARCHITECTURE.md)
