# Fase 04 — OBD

Status: sete documentos redigidos; revisão documental concluída.  
Fonte: [DECISIONS.md](../../DECISIONS.md).  
Plano geral: [DOCUMENTATION_PLAN.md](../../DOCUMENTATION_PLAN.md).

## Escopo documental

Adaptador, consultas e dados disponíveis, prioridades, cache, reconexão e aquisição adaptativa. A fase não transforma um sinal desejado em sinal disponível.

| Documento | Foco |
| --- | --- |
| [ObdArchitecture](ObdArchitecture.md) | Fronteiras entre transporte, aquisição, métricas e UI. |
| [AdapterCapability](AdapterCapability.md) | Inventário de capacidade comprovada por adaptador/veículo. |
| [SignalCatalog](SignalCatalog.md) | Sinais desejados, candidatos e estados de disponibilidade. |
| [AcquisitionScheduler](AcquisitionScheduler.md) | Demanda adaptativa e prioridades, sem frequências inventadas. |
| [DataQuality](DataQuality.md) | Validade, idade, ausência e proveniência de uma leitura. |
| [Reconnection](Reconnection.md) | Falha, encerramento e tentativa de retomada limitada. |
| [ValidationProtocol](ValidationProtocol.md) | Ensaios que podem transformar hipótese em evidência. |

## Critério de saída

Matriz de sinais, limites e protocolo de capacidade real documentados. A matriz preenchida depende da identificação e do ensaio no adaptador/veículo do usuário.

## Revisão

[REVIEW.md](REVIEW.md) registra a cobertura e as pendências preservadas. A revisão não confirma PIDs, taxas, protocolo Bluetooth, suporte a óleo/boost/tensão nem estabilidade em estrada.

## Controle de decisões

Estes documentos organizam o trabalho; não aprovam algoritmos, bibliotecas, PIDs, taxas ou capacidades ainda não decididas. Consulte [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md). Uma revisão de consistência não equivale à validação de hardware nem à aprovação de novas decisões.
