---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Serviço em primeiro plano

## Objetivo

Definir o limite de uso de um foreground service (FGS) para uma sessão ativa de dispositivo conectado. Um FGS é uma possibilidade de implementação para uma operação contínua, visível e justificável; não é uma decisão de manter o aplicativo permanentemente em execução.

## Regra de produto

O produto pede monitoramento adaptativo (DEC-024), investigação completa sob demanda (DEC-025) e eficiência (DEC-026). Portanto, atividade contínua só é admissível enquanto uma sessão de direção realmente a justificar. A abertura de diagnóstico não autoriza uma coleta contínua fora de uma sessão; áudio e OBD não justificam, por si, acordar o app sem necessidade percebida.

## Evidência de plataforma

Para aplicativos destinados ao Android 14 ou superior, o sistema exige declarar um tipo de FGS apropriado e as permissões correlatas. O tipo `connectedDevice` é destinado a interação com dispositivos Bluetooth, NFC, infravermelho, USB ou rede externa. Iniciar FGS a partir do segundo plano possui restrições desde Android 12; não é um mecanismo geral de ativação automática.

| Cenário | Posição desta documentação |
| --- | --- |
| Sessão de direção visível, OBD conectado e aquisição necessária | Candidato a FGS `connectedDevice`; requer protótipo e justificativa de UX. |
| App apenas aberto, sem conexão/necessidade ativa | Não manter FGS por padrão. |
| App controla mídia de terceiros, mas não reproduz áudio próprio | Não assumir FGS `mediaPlayback`. |
| App é dono de reprodução em uma evolução futura | Avaliar `mediaPlayback` separadamente, com escopo e política próprios. |
| Evento do rádio com app em segundo plano | Não presumir que pode iniciar FGS; validar exceção aplicável ou usar ação do usuário. |

O nome do tipo e o manifesto acima são evidência da plataforma, não uma escolha fechada de implementação. A versão Android alvo e o modo de operação do telefone continuam OPEN-003 e OPEN-004.

## Contrato de uma sessão candidata

Se a validação aprovar um FGS, a sessão deve obedecer a estes limites:

1. Iniciar apenas por transição permitida pelo Android e compreensível ao usuário.
2. Exibir notificação de serviço com estado honesto (por exemplo, conectando, OBD ativo ou conexão perdida).
3. Parar ao encerrar a sessão, quando a capacidade necessária deixa de existir ou mediante ação do usuário.
4. Fechar transporte Bluetooth, capturas de áudio e trabalho recorrente associado antes da parada.
5. Publicar `limited` ou `failed` se o sistema impedir a inicialização; não tentar reinício em laço.

`POST_NOTIFICATIONS` é necessário para notificações comuns no Android 13+, mas não é pré-requisito para iniciar um FGS; ainda assim, a notificação do FGS deve existir. A permissão negada altera a visibilidade da notificação e precisa ser tratada como estado de produto.

## Não decidido

- existência de FGS na primeira implementação;
- SDK mínimo/alvo e declarações finais do manifesto;
- canal, texto, prioridade e controles da notificação;
- recuperação após o usuário parar o FGS pelo sistema;
- uso de associação de dispositivo companheiro.

## Referências

- [Foreground service types — Android Developers](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Restrict foreground service launches from the background — Android Developers](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Notification runtime permission — Android Developers](https://developer.android.com/develop/ui/compose/notifications/notification-permission)
- [Permissions](Permissions.md) · [Power management](PowerManagement.md) · [OPEN-003, OPEN-004, OPEN-012](../../TODO_ARCHITECTURE.md)
