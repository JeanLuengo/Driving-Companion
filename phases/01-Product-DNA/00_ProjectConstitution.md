---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Constituição do projeto

## Propósito e autoridade

Esta constituição organiza as decisões existentes; não cria uma autoridade superior a [DECISIONS.md](../../DECISIONS.md). Em caso de conflito, prevalece o registro de decisões. Alterações futuras de produto precisam ser explicitamente decididas pelo proprietário antes de serem tratadas como aprovadas.

## Princípios vinculantes

| ID | Princípio | Origem |
| --- | --- | --- |
| PC-01 | Complementar o painel original, sem disputar sua função. | DEC-003 |
| PC-02 | Executar no celular principal, com áudio no rádio Bluetooth. | DEC-004 |
| PC-03 | Manter a música protagonista e a hierarquia da Home. | DEC-007–011 |
| PC-04 | Reservar detalhes de desempenho e diagnóstico a áreas próprias. | DEC-012 |
| PC-05 | Preservar frequência e amplitude musical no espectro. | DEC-015–016 |
| PC-06 | Separar intenção de condução de saúde do veículo. | DEC-021 |
| PC-07 | Traduzir dados em informação compreensível. | DEC-022–023 |
| PC-08 | Justificar processamento, bateria e armazenamento. | DEC-024–026 |
| PC-09 | Manter histórico regular de 10 dias e ocorrências excepcionais persistentes. | DEC-027–028 |
| PC-10 | Documentar antes de implementar, sem transformar hipóteses em requisitos. | DEC-001–002, DEC-029 |

## Limites de interpretação

A ausência de velocidade e conta-giros é uma restrição da Home, não uma proibição de usar RPM no processamento ou em uma área técnica. A redução de distrações não proíbe os alertas de saúde solicitados. O requisito de três manômetros não prova disponibilidade dos três sinais no adaptador.

A base Kotlin/Compose está decidida. Bibliotecas, versões, banco, fórmulas e protocolos internos não se tornam aprovados apenas por aparecerem em documentação anterior.

## Política documental

Cada requisito deve apontar para uma decisão. Um detalhamento não coberto pelas decisões deve ser rotulado como proposta ou pendência. Uma revisão editorial confirma consistência documental; não equivale a validação em hardware nem aprovação de novas escolhas.

## Checklist de revisão

- A proposta preserva o foco musical e a ordem da Home?
- Óleo e coolant permanecem fora de Driver Intent?
- A política de armazenamento preserva os 10 dias?
- As escolhas técnicas não decididas estão identificadas?
- Alguma afirmação depende de uma capacidade ainda não testada?

A falha em um item impede declarar o documento pronto para orientar a implementação correspondente.

## Referências

[Visão](01_ProductVision.md) · [Requisitos funcionais](04_FunctionalRequirements.md) · [Pendências](../../TODO_ARCHITECTURE.md)
