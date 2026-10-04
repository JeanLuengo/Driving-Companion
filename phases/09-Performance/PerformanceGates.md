---
phase: 9
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Gates de performance

## Gate documental

Um orçamento só pode ser aprovado quando há ambiente, workload, baseline, repetição, medida e limite proposto registrados.

## Gates de implementação

| Gate | Prova exigida |
| --- | --- |
| recursos | todos os indicadores acordados dentro do orçamento em workloads relevantes |
| funcional | otimização não quebra decisões, qualidade ou retenção |
| degradação | falha/reconexão não cria loop de CPU, bateria ou notificações |
| lifecycle | saída da tela reduz espectro/diagnóstico conforme contrato |
| persistência | 10 dias e ocorrências sobrevivem à política de limpeza |
| regressão | comparação reproduzível com baseline/versão anterior |

Sem orçamento numérico aprovado, o gate reporta “medição ausente”, não “aprovado”. Uma passagem estreita não prova o aplicativo inteiro; cada workload relevante precisa de cobertura.

## Referências
[Orçamentos](ResourceBudgets.md) · [Workloads](WorkloadMatrix.md) · [OPEN-018](../../TODO_ARCHITECTURE.md)
