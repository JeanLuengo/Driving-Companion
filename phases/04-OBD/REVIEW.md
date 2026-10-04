# Revisão da Fase 4 — OBD

Data: 2026-09-08. Resultado: sete documentos redigidos e revisão de consistência concluída. A fase define contratos e ensaios para a aquisição OBD-II Bluetooth decidida; não implementa transporte, consulta o veículo, identifica adaptador nem comprova métrica.

## Entregas

| Documento | Pergunta respondida |
| --- | --- |
| [ObdArchitecture](ObdArchitecture.md) | Como separar UI, transporte, qualificação e domínio? |
| [AdapterCapability](AdapterCapability.md) | O que transforma uma alegação de adaptador em capacidade por perfil? |
| [SignalCatalog](SignalCatalog.md) | O que o produto deseja versus o que está comprovado? |
| [AcquisitionScheduler](AcquisitionScheduler.md) | Como demanda adaptativa limita aquisição sem definir taxa inventada? |
| [DataQuality](DataQuality.md) | Como valor, idade, origem e falha chegam aos consumidores? |
| [Reconnection](Reconnection.md) | Como falhar, encerrar e retomar sem dados falsos ou loop? |
| [ValidationProtocol](ValidationProtocol.md) | Qual ensaio produz evidência para adaptar o perfil? |

## Cobertura das decisões

| Decisões | Cobertura |
| --- | --- |
| DEC-003–005 | painel complementar, telefone principal e OBD Bluetooth preservados |
| DEC-011–012 | três instrumentos e telemetria detalhada são requisitos, não disponibilidade presumida |
| DEC-021–023 | Intent/Health separados; dados qualificados e explicações limitadas por evidência |
| DEC-024–026 | scheduler por demanda, diagnóstico sob demanda e economia de recursos |
| DEC-027–028 | qualidade/contexto acompanha registros; política de retenção permanece Fase 6 |
| DEC-029–030 | documentação modular, revisão e limites explícitos |

## Pendências preservadas

- OPEN-003: aparelho/Android de referência.
- OPEN-006: adaptador, protocolo e matriz efetiva de sinais.
- OPEN-007: prioridades, frequências, timeout e reconexão medidos.
- OPEN-008: idade/qualidade final e apresentação pela UI.
- OPEN-009–011: consumo de sinais por Intent, economia, Health e Coach.
- OPEN-013–015 e OPEN-018: retenção, banco e orçamento de recursos.

Nenhuma taxa, PID, unidade, fórmula, adaptador, biblioteca, mecanismo concorrente ou política numérica foi aprovada por esta revisão. O termo “boost”, “óleo” ou “bateria” em uma decisão de UI não é prova de aquisição OBD.

## Verificação documental

- Os sete documentos previstos existem e estão indexados no README.
- Sinais de produto e capacidade técnica foram mantidos em colunas/estados separados.
- Dados ausentes, obsoletos, inválidos, não suportados e transporte indisponível não se confundem.
- A UI permanece dependente de estados qualificados, nunca de transporte OBD direto.
- A matriz de teste inclui coexistência de rádio e OBD, falhas e encerramento.

## Limite e próximo trabalho

A Fase 4 torna possível levantar um perfil OBD real e preparar contratos das engines. A implementação de métricas, scheduler e instrumentos continua bloqueada onde depende de OPEN-006–008. A próxima fase deve documentar engines, preservando que fórmulas, limiares e entradas ainda precisam de decisão/evidência.
