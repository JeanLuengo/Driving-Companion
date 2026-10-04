---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Eventos e comunicação assíncrona

## Posição deste documento

“EventBus” aparece no plano original como um documento de arquitetura. Não existe decisão aprovada de usar uma biblioteca ou padrão chamado EventBus. Este documento define apenas o que a arquitetura precisa comunicar e os cuidados para não criar acoplamento ou perda silenciosa de informação.

## Estado versus evento

| Conceito | Pergunta que responde | Exemplo |
| --- | --- | --- |
| estado | “como está agora?” | OBD indisponível; música em pausa; métrica obsoleta |
| intenção | “o que o usuário pediu?” | abrir diagnóstico; controlar faixa |
| evento | “o que aconteceu?” | conexão perdida; ocorrência candidata; compartilhamento solicitado |
| registro | “o que deve ser consultável depois?” | log regular; ocorrência excepcional |

Não usar um evento efêmero para representar um estado que a UI pode perder ao recompor. Não persistir todo evento sem política. Não usar registro histórico como substituto do estado atual.

## Eventos conceituais

| Evento | Emissor lógico | Consumidor lógico | Garantias a especificar |
| --- | --- | --- | --- |
| capacidade alterada | Session | UI/orquestração | ordem, duplicação, recuperação |
| leitura recebida | Aquisição | Metrics | qualidade, unidade, instante |
| investigação solicitada | UI/Diagnostics | Scheduler | cancelamento, prioridade |
| estado de domínio atualizado | Intent/Health/Audio | UI/regras | deduplicação, idade |
| ocorrência candidata | Regras | History/Notification | severidade, contexto, idempotência |
| compartilhamento solicitado | UI | History/exportação | consentimento, formato, falha |

## Garantias mínimas

1. A perda de um evento não pode fabricar uma leitura.
2. Repetição não pode criar várias ocorrências persistentes sem regra de deduplicação.
3. Consumidores devem poder reconstruir estado atual sem reproduzir toda a história.
4. Encerrar a sessão deve cancelar trabalhos pendentes de forma observável.
5. Evento de notificação não confirma que o usuário viu o alerta.

## Opções abertas

Fluxo reativo Kotlin, barramento explícito, canais, callbacks ou outro mecanismo permanecem OPEN-001. A futura decisão deve comparar: lifecycle, backpressure, testes, ordenação, repetição, erro, observabilidade e custo no dispositivo de referência. O nome “EventBus.md” não é autorização para adicionar dependência externa.

## Referências

[Comunicação](ModuleCommunication.md) · [State Machine](StateMachine.md) · [OPEN-001/002](../../TODO_ARCHITECTURE.md)
