---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Protocolo de validação OBD

## Objetivo

Definir como obter evidência reprodutível da capacidade real antes de implementar instrumentos, engines, alertas ou frequências. O protocolo cria um perfil por combinação de telefone, veículo e adaptador; ele não certifica outros carros.

## Pré-condições

1. Registrar identificação não sensível de telefone/Android, veículo/motorização e adaptador/firmware quando disponível.
2. Confirmar permissão Bluetooth e pareamento; registrar se o rádio está conectado como rota de áudio.
3. Definir local e condição segura de ensaio. Não usar o celular durante a condução para executar testes.
4. Registrar versão do aplicativo/roteiro e horário. Não registrar localização, placas, contatos ou outros dados pessoais sem necessidade.

## Roteiro

| Etapa | Ação | Evidência esperada |
| --- | --- | --- |
| 1 | conectar rádio e OBD | estados independentes, com timestamps |
| 2 | estabelecer transporte OBD | sucesso/falha e causa observada |
| 3 | executar perfil de descoberta/capacidade | resultado de cada sinal como nãoTestado/respondido/válido/etc. |
| 4 | repetir amostras em condição documentada | latência, falhas e consistência observadas |
| 5 | abrir diagnóstico | diferença mensurável na demanda, sem prometer todos os sinais |
| 6 | interromper transporte/permite/revogar | degradação, liberação de recursos e recuperação segura |
| 7 | encerrar sessão | nenhum trabalho/conexão permanece sem justificativa |

## Resultado por sinal

Para cada sinal, anexar perfil, condição, unidade/origem, amostras, tempo, sucesso/falha e classificação. Uma classificação `válido` exige evidência de repetição e coerência contextual, mas não é diagnóstico do veículo. Um sinal que falhar deve manter a causa “inconclusiva” até se distinguir problema de transporte, configuração e suporte.

## Critérios de saída de OPEN-006 e OPEN-007

- OPEN-006 pode ser reduzido somente quando o perfil identifica adaptador/veículo e produz matriz por sinal.
- OPEN-007 pode ser proposto somente depois de medição de demanda, latência, timeout, taxa efetiva, falha e custo de recursos.
- A decisão de exibir um dos três instrumentos da Home exige sinal validado ou uma decisão explícita de UX para capacidade ausente; nunca um substituto calculado em silêncio.

## Referências

[Capacidade do adaptador](AdapterCapability.md) · [Scheduler](AcquisitionScheduler.md) · [Reconexão](Reconnection.md) · [OPEN-003, OPEN-006–008, OPEN-018](../../TODO_ARCHITECTURE.md)
