---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Permissões e consentimento

## Objetivo

Definir uma política de mínimo privilégio para os recursos Android candidatos. O manifesto final, o SDK alvo e a lista de permissões só podem ser fechados após os testes do dispositivo e das integrações escolhidas.

## Princípios

1. Pedir uma permissão apenas quando a pessoa aciona uma capacidade compreensível e necessária.
2. Separar autorização de rádio, OBD, espectro e notificações; uma concessão não autoriza as outras.
3. Tratar recusa, revogação e “não perguntar novamente” como estados normais, com caminho alternativo.
4. Não solicitar localização, contatos, telefone, armazenamento amplo ou acessibilidade por conveniência. Não são decisões atuais do produto.
5. Registrar o motivo funcional, não dados sensíveis de permissão, para diagnóstico do app.

## Inventário condicional

| Permissão/capacidade | Quando pode ser necessária | Momento de solicitação | Situação atual |
| --- | --- | --- | --- |
| `BLUETOOTH_CONNECT` | comunicar com rádio/OBD já pareados em Android 12+ | configurar/conectar dispositivo | candidata; validar |
| `BLUETOOTH_SCAN` | procurar dispositivo OBD | ação explícita de descoberta | condicional; evitar em uso normal |
| `POST_NOTIFICATIONS` | avisos de Health/Coach em Android 13+ | ao habilitar alertas, após explicar valor | candidata; DEC-023 pede alertas, não timing |
| `RECORD_AUDIO` | experimento/uso aprovado do espectro real | ao habilitar espectro que precisa dela | condicional; OPEN-005 |
| declaração/permissão de FGS | sessão de dispositivo conectado aprovada | instalação e início permitido do serviço | condicional; OPEN-004 |
| Companion Device Manager | associação de dispositivo realmente aprovada | fluxo específico de pareamento | alternativa em avaliação; não decidida |

As permissões Bluetooth modernas são de execução e exibem o grupo “dispositivos próximos”. `POST_NOTIFICATIONS` é de execução no Android 13+, e sua recusa bloqueia notificações comuns; a necessidade de notificação de FGS continua existindo mesmo que o usuário não conceda a permissão.

## Fluxos de consentimento

### OBD

Tela de configuração descreve que o app falará com o adaptador selecionado para ler telemetria. Solicita conexão; solicita scan somente se o usuário optar por localizar/adicionar adaptador. Negação mantém Home e configurações disponíveis, com telemetria marcada como indisponível.

### Espectro

A explicação precisa dizer que a permissão é necessária para tentar analisar áudio. Nenhuma promessa deve afirmar que ela oferece análise de qualquer player. Negação mantém metadados/controles que existirem e coloca o espectro em estado limitado.

### Alertas

Como DEC-019 evita distrações pessoais e DEC-023 pede alertas sérios, o pedido deve ocorrer no contexto de ativar alertas de saúde/coach. Antes de uma política de gravidade, repetição e silenciamento, essa capacidade permanece OPEN-012.

## Matriz de teste

Para cada permissão candidata: primeira concessão, recusa, revogação em Configurações, retorno ao app e mudança de versão Android. O resultado esperado é informação honesta e recuperação acionável, nunca bloqueio silencioso ou tentativa contínua de solicitação.

## Referências

- [Bluetooth permissions — Android Developers](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions)
- [Notification runtime permission — Android Developers](https://developer.android.com/develop/ui/compose/notifications/notification-permission)
- [Foreground service types — Android Developers](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Bluetooth](Bluetooth.md) · [Media session](MediaSession.md) · [OPEN-003–005, OPEN-012](../../TODO_ARCHITECTURE.md)
