---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Objetivos do produto

## Método

Os objetivos abaixo traduzem decisões em resultados verificáveis. Os critérios descrevem o que deverá ser demonstrado; nenhum teste de aplicativo ou hardware foi executado nesta fase.

| ID | Resultado | Evidência de aceitação | Origem |
| --- | --- | --- | --- |
| GOAL-01 | Home musical clara. | Revisão do layout confirma espectro dominante, cinco grupos na ordem definida e ausência de velocímetro/conta-giros. | DEC-007–010 |
| GOAL-02 | Música representada fielmente. | Com áudio constante e telemetria variável, a amplitude do espectro não muda por causa da telemetria; frequências permanecem ordenadas. | DEC-015–016 |
| GOAL-03 | Telemetria complementar. | Três instrumentos especificados com ponteiro e número secundário, sem substituir o espectro por diagnóstico. | DEC-011–012 |
| GOAL-04 | Intenção distinta de saúde. | Mantidas as entradas de intenção, variar óleo/coolant não altera Driver Intent. | DEC-021 |
| GOAL-05 | Diagnóstico compreensível. | Uma métrica adquirida tem significado explicado; score e pontos de atenção possuem especificação própria. | DEC-022–023 |
| GOAL-06 | Coleta proporcional à necessidade. | Cenários normal, mudança de contexto e diagnóstico aberto demonstram prioridades diferentes de aquisição. | DEC-024–025 |
| GOAL-07 | Histórico útil. | Cenário de envelhecimento preserva os 10 dias regulares e mantém ocorrências excepcionais fora dessa janela. | DEC-027–028 |
| GOAL-08 | Integração no telefone principal. | Teste de plataforma demonstra o fluxo rádio/OBD/mídia/navegação, com limitações registradas. | DEC-004–006 |
| GOAL-09 | Uso justificado de recursos. | Relatório relaciona processamento e armazenamento ao benefício entregue, com medição no aparelho de referência. | DEC-026 |

## Protocolo de avaliação

Para cada cenário, registrar entrada, ação, resultado esperado, evidência e limitações. Testes de interface, domínio e dispositivo não são intercambiáveis: um mock de Bluetooth não comprova ativação automática real; uma imagem não comprova legibilidade ao dirigir.

## Metas ainda não fixadas

Não há compromisso aprovado de FPS, CPU, RAM, consumo por hora, tempo de conexão ou tempo de leitura em milissegundos. A Fase 9 deverá propor método de medição e orçamento de recursos; números só passam a ser requisitos após decisão.

## Dependências de entrega

Algoritmos de score e intenção, conjunto de PIDs, permissões e política de dados indisponíveis são pendências. Sua existência não invalida os objetivos, mas impede declarar a implementação pronta.

## Referências

[Requisitos funcionais](04_FunctionalRequirements.md) · [Qualidade](05_NonFunctionalRequirements.md) · [Registro de pendências](../../TODO_ARCHITECTURE.md)
