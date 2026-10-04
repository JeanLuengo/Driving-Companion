---
phase: 9
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Matriz de workloads

| ID | Cenário | Capacidades |
| --- | --- | --- |
| W0 | app inativo | baseline |
| W1 | Home musical sem OBD | mídia/espectro quando disponível |
| W2 | sessão OBD essencial | rádio + OBD + Home |
| W3 | diagnóstico aberto | aquisição ampliada sob demanda |
| W4 | conexão degradada | falha/reconexão limitada |
| W5 | consulta de histórico | leitura local sem sessão intensa |
| W6 | exportação selecionada | snapshot/artefato, sem envio automático |

Cada workload deve fixar duração, dataset/condição e expectativa funcional antes da medição. W3 não vira o modo permanente; W4 precisa provar ausência de loop; W1 mede espectro somente se a integração real funcionar.

Não comparar cenários com condições diferentes como se fossem regressão. Resultados de um perfil não são universais.

## Referências
[Plano de medição](MeasurementPlan.md) · [Scheduler OBD](../04-OBD/AcquisitionScheduler.md) · [Power Android](../03-Android/PowerManagement.md)
