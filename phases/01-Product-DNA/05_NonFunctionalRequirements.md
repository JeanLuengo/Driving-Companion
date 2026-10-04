---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Requisitos não funcionais

## Requisitos derivados

| ID | Qualidade | Regra verificável | Origem |
| --- | --- | --- | --- |
| NFR-001 | Atenção | Home não inclui velocímetro/conta-giros nem diagnóstico denso para substituir a música. | DEC-003, DEC-007–009 |
| NFR-002 | Legibilidade | Controles grandes, traços minimalistas e leitura primária por ponteiros. | DEC-010–011, DEC-014 |
| NFR-003 | Integridade visual | Dados do carro não alteram a amplitude nem a ordem das frequências do espectro. | DEC-015–016 |
| NFR-004 | Coerência de domínio | Óleo e coolant não influenciam Driver Intent. | DEC-021 |
| NFR-005 | Eficiência | Diagnóstico completo não executa permanentemente sem demanda; aquisição diferencia necessidades. | DEC-024–026 |
| NFR-006 | Continuidade histórica | Ocorrências excepcionais sobrevivem à expiração da janela regular de 10 dias. | DEC-027–028 |
| NFR-007 | Plataforma | Implementação utiliza Android nativo com Kotlin e Jetpack Compose. | DEC-020 |
| NFR-008 | Rastreabilidade documental | Cada requisito aponta para decisão; hipóteses não são tratadas como aprovação. | DEC-001, DEC-029 |

## Como verificar

NFR-001/002 exigem revisão de interface e futura avaliação de uso. NFR-003/004 permitem testes com entradas controladas, independentemente da conectividade real. NFR-005 exige observar consultas e processamento nos cenários de uso. NFR-006 exige simulação de tempo e ciclo de persistência. Nenhuma dessas verificações foi realizada sobre um aplicativo nesta fase.

## Qualidades ainda a especificar

Não há valores aprovados de latência, FPS, CPU, RAM, bateria por hora, tamanho máximo de base ou disponibilidade. A Fase 9 deverá apresentar condições de medição antes de propor limites.

Compatibilidade Android, recuperação após desconexão, tratamento de dados ausentes, acessibilidade, privacidade, segurança de exportação, criptografia e backup necessitam de detalhamento nas fases responsáveis. São pendências, não requisitos novos implicitamente aprovados.

## Prevenção de contradições

Eficiência não permite descartar o histórico regular. Baixa distração não elimina notificações sérias do veículo. Kotlin/Compose não determina automaticamente as bibliotecas de concorrência, persistência ou comunicação. Não usar percentuais estimados em versões antigas como orçamento obrigatório.

## Evidência para implementação

Antes de declarar um requisito atendido, registrar ambiente, procedimento, resultado e limitações. Documentação consistente é apenas uma entrada para esse processo, não sua comprovação.

## Referências

[Objetivos](02_ProductGoals.md) · [Requisitos funcionais](04_FunctionalRequirements.md) · [Pendências](../../TODO_ARCHITECTURE.md)
