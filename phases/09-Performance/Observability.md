---
phase: 9
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Observabilidade técnica

## Objetivo

Medir falhas e recursos sem criar outra fonte de consumo ou persistir dados pessoais desnecessários.

| Sinal técnico | Uso |
| --- | --- |
| início/fim de sessão e workload | delimitar amostra |
| transições de capacidade | correlacionar rádio/OBD/mídia sem confundi-los |
| latência, timeout e taxa útil | avaliar scheduler/transporte |
| duração de captura/renderização | localizar custo do espectro/UI |
| escrita, limpeza e tamanho | validar retenção/persistência |
| falha e versão | reproduzir regressão |

Logs de performance não devem conter conteúdo de áudio, localização, contatos, segredos Bluetooth ou dump integral de telemetria. Nível, buffer, retenção e exportação técnica precisam de decisão; builds de produção não herdam coleta de ensaio automaticamente.

## Referências
[Governança](../06-Persistence/DataGovernance.md) · [Plano de medição](MeasurementPlan.md) · [OPEN-018–020](../../TODO_ARCHITECTURE.md)
