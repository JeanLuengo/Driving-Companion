---
phase: 9
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Plano de medição

## Objetivo

Converter eficiência de CPU, bateria e armazenamento (DEC-026) em evidência reproduzível. Não existe orçamento aprovado antes de definir telefone/Android, veículo/adaptador, versão do app e workload.

## Protocolo

1. Registrar dispositivo, Android, bateria, temperatura/energia disponível, versão do app, rádio, adaptador e permissões.
2. Medir baseline com app fechado/inativo em duração comparável.
3. Executar workload definido sem interação insegura durante condução.
4. Repetir ensaio e conservar dispersão/falhas, não apenas melhor resultado.
5. Comparar com baseline e proposta de orçamento; registrar regressões.

Resultados devem incluir duração, condições, ferramentas/versões e limitações. Um emulador pode apoiar testes funcionais, mas não prova consumo Bluetooth, áudio ou bateria do telefone real.

## Referências
[Workloads](WorkloadMatrix.md) · [Orçamentos](ResourceBudgets.md) · [OPEN-003, OPEN-018](../../TODO_ARCHITECTURE.md)
