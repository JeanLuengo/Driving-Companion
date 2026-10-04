---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Ativação e trabalho em segundo plano

## Objetivo

Delimitar o que a expressão “começar quando o rádio conectar” significa no Android. DEC-006 é uma decisão de experiência desejada; não é uma permissão para iniciar tela, conexão ou serviço em qualquer condição de processo.

## Regras da plataforma aplicáveis

Android 8 restringe receivers implícitos registrados no manifesto e orienta que receivers executem trabalho curto. Android 10 restringe inícios de Activity a partir do segundo plano. Android 12 restringe início de foreground service no segundo plano. Logo, um receiver de Bluetooth deve registrar e publicar contexto; não deve conter a sessão inteira, fazer consultas OBD demoradas ou forçar a abertura da UI.

Alguns broadcasts de conexão Bluetooth são exceções às restrições de broadcasts implícitos. Isso melhora a possibilidade de observação do evento, mas não resolve regras de Activity/FGS, coexistência rádio+OBD, permissões ou política de retomada.

## Estratégias avaliadas, sem escolha

| Estratégia | Pode resolver | Não comprova | Estado |
| --- | --- | --- | --- |
| ação explícita/notificação do usuário | início deliberado de sessão | automação sem toque | candidata segura para teste |
| app em primeiro plano | resposta imediata ao evento | continuidade no background | cenário de validação |
| receiver Bluetooth | observação curta do contexto | trabalho longo ou abertura de UI | evidência de plataforma; desenho pendente |
| FGS `connectedDevice` | trabalho contínuo justificado | autorização universal para iniciá-lo | condicional a teste |
| Companion Device Manager | fluxo de pareamento/algumas permissões de background | conexão por si só ou suporte ao adaptador | alternativa não decidida |
| trabalho agendado | manutenção adiável | aquisição de telemetria em tempo real | avaliar na Fase 6/9 |

Companion Device Manager pode facilitar o pareamento e, com permissões específicas, permitir execução/background ou início de FGS em certas condições. Ele não cria a conexão por conta própria nem torna a automação do produto aprovada. A relevância para um adaptador OBD ainda não identificado deve ser demonstrada.

## Matriz mínima de validação de DEC-006

| Contexto | O que testar | Resultado que pode ser declarado somente se passar |
| --- | --- | --- |
| app aberto | rádio conecta; usuário inicia sessão | atualização de estado e preparação permitida |
| app em segundo plano | rádio conecta | qual caminho de retomada o Android permite sem violar UX |
| processo morto | rádio conecta | se existe sinal observável e como a UI pode ser apresentada legitimamente |
| OBD já pareado | iniciar conexão após ação permitida | coexistência e tempo de preparação |
| permissão negada | rádio conecta | ausência de trabalho/loop e explicação acionável |
| rádio desconecta | durante sessão | degradação e liberação de recursos corretas |

Até a conclusão dessa matriz, a frase correta é: “o app detecta/consulta o contexto quando a plataforma permite e oferece o fluxo de direção”; não “o app abre sozinho sempre que o rádio conecta”.

## Trabalho adiável

Limpeza de histórico, exportação ou outras operações não urgentes poderão usar mecanismo de trabalho agendado após Fase 6/9 definir requisitos. Não usar tarefa agendada para prometer aquisição contínua ou alertas imediatos. A priorização de diagnóstico continua vinculada à sessão e à tela de diagnóstico, conforme DEC-024–025.

## Referências

- [Broadcasts overview — Android Developers](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
- [Background activity launches — Android Developers](https://developer.android.com/guide/components/activities/secure-bal)
- [Companion device pairing — Android Developers](https://developer.android.com/develop/connectivity/bluetooth/companion-device-pairing)
- [Foreground service restrictions — Android Developers](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [OPEN-003, OPEN-004, OPEN-016](../../TODO_ARCHITECTURE.md)
