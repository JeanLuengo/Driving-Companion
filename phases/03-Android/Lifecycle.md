---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Ciclo de vida e sessão de direção

## Objetivo

Transformar callbacks de Activity, processo, Bluetooth, permissões e eventual serviço em uma sessão explícita. Ciclo de vida Android não é estado de domínio: ele informa disponibilidade de recursos, mas não calcula Health, Coach ou Driver Intent.

## Estados conceituais da sessão

```mermaid
stateDiagram-v2
  [*] --> inativa
  inativa --> preparando: ação do usuário ou contexto permitido
  preparando --> pronta: requisitos mínimos atendidos
  preparando --> limitada: permissão/capacidade ausente
  pronta --> ativa: usuário inicia sessão
  ativa --> limitada: rádio, OBD, mídia ou permissão se degrada
  limitada --> ativa: capacidade essencial recuperada
  ativa --> encerrando: usuário ou fim da sessão
  limitada --> encerrando: usuário ou política futura
  encerrando --> inativa
```

O conjunto de requisitos mínimos para `pronta`, a política de pausa e a recuperação depois de morte de processo continuam OPEN-002. Em particular, o produto não decidiu se uma sessão pode continuar sem OBD, sem rádio ou sem mídia; a UI pode estar disponível em cada caso, mas a semântica de “sessão ativa” precisa de decisão e teste.

## Eventos de plataforma e efeito permitido

| Evento | Efeito na orquestração | Efeito proibido |
| --- | --- | --- |
| Activity em primeiro plano | pode renderizar e aceitar ações | reiniciar coleta intensiva sem estado de sessão |
| Activity em segundo plano | reduzir recursos que só atendem UI | fingir que conexões externas continuam vivas |
| permissão revogada | capacidade correspondente vira limitada | manter acesso por cache como se autorizado |
| rádio/OBD desconecta | atualizar somente aquela capacidade | apagar histórico ou inventar métrica |
| processo é morto | conexões e memória não são consideradas preservadas | assumir retomada automática idêntica |
| diagnóstico aberto | elevar demanda de investigação | tornar investigação completa permanente |

O Android pode matar o processo em segundo plano; conexões não devem ser modeladas como duráveis apenas porque um estado em memória dizia `connected`. No retorno, o app reavalia permissões, adaptadores disponíveis, sessão persistida quando houver e qualidade/idade de leituras antes de mostrar informação operacional.

## Estado de UI após retorno

| Situação | Resposta de interface esperada |
| --- | --- |
| capacidade continua pronta | oferecer retomada conforme política aprovada |
| OBD não está conectado | manômetros e diagnóstico explicitam indisponibilidade/idade, sem zero artificial |
| mídia indisponível | preservar a Home, ocultar/explicar somente a capacidade de mídia afetada |
| sessão anterior interrompida pelo sistema | explicar interrupção e solicitar ação compatível |
| usuário encerrou sessão | não reiniciar silenciosamente |

## Critérios de verificação

- Rotação, alternância de app, bloqueio de tela e morte de processo não mudam um dado ausente para válido.
- Abertura de diagnóstico aumenta demanda enquanto a tela está aberta; saída reduz a demanda segundo a política futura.
- Cada desconexão recebe timestamp e escopo de capacidade.
- Nenhum callback abre uma Activity ou FGS sem validar as restrições atuais do Android.

## Referências

- [Background execution limits — Android Developers](https://developer.android.com/about/versions/oreo/background.html)
- [Background tasks](BackgroundTasks.md) · [Foreground service](ForegroundService.md) · [State machine da Fase 2](../02-Architecture/StateMachine.md) · [OPEN-002, OPEN-008](../../TODO_ARCHITECTURE.md)
