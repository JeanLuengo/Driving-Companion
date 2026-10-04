---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Bluetooth: rádio e OBD-II

## Objetivo

Modelar duas relações Bluetooth distintas: o rádio VW usado como saída de áudio (DEC-004 e DEC-006) e o adaptador OBD-II que fornece telemetria (DEC-005). Não se presume protocolo, perfil, nome de dispositivo ou possibilidade de manter ambas as relações em todos os telefones.

## Capacidades independentes

```mermaid
stateDiagram-v2
  [*] --> desconhecido
  desconhecido --> semPermissao: permissão necessária
  desconhecido --> pronto: permissão e Bluetooth disponíveis
  pronto --> conectando: pedido do usuário/sessão permitida
  conectando --> conectado
  conectando --> falhou
  conectado --> pronto: desconexão
  falhou --> pronto: nova tentativa autorizada
```

Este ciclo existe de maneira independente para `radio` e `obd`. `radio.connected` pode ser um gatilho de interesse para a experiência desejada, mas nunca é sinônimo de `obd.connected`, `telemetry.valid` ou `media.available`.

## Permissões e pareamento

Em Android 12 (API 31) ou superior, `BLUETOOTH_CONNECT` é permissão de execução para comunicação com dispositivos já pareados; `BLUETOOTH_SCAN` é necessária quando o app procura dispositivos. `BLUETOOTH_ADVERTISE` não é pertinente enquanto o aplicativo não se torna detectável. Para versões anteriores, permissões Bluetooth legadas podem ser declaradas com limite de SDK conforme a documentação Android.

A primeira versão deve preferir o dispositivo OBD previamente pareado e uma configuração explícita a varredura contínua. Isso reduz consumo e coleta desnecessária. Caso seja necessário descobrir o adaptador, a solicitação deve explicar o motivo e ser feita no fluxo de configuração, não ao entrar na Home.

O Android permite declarar que resultados de scan não são usados para inferir localização; isso é uma afirmação de privacidade que só pode ser feita se o produto realmente não fizer essa inferência. Não há autorização nesta documentação para requerer localização.

## Rádio como sinal de contexto

Eventos Bluetooth de conexão de perfil aparecem entre as exceções de broadcasts implícitos, mas a própria documentação recomenda cautela com receivers em segundo plano. O evento deve ser traduzido para estado de contexto (`radioConnected`/`radioDisconnected`) e registrado com horário; não deve iniciar trabalho longo dentro do receiver nem abrir a interface de forma inesperada.

| Evento observado | Ação permitida na arquitetura | Ação não presumida |
| --- | --- | --- |
| Rádio conecta | Atualizar contexto e oferecer/retomar sessão conforme teste | Abrir Activity automaticamente |
| Rádio desconecta | Atualizar estado e encerrar/reduzir recursos conforme política futura | Declarar que OBD caiu sem observar OBD |
| OBD conecta | Iniciar aquisição somente se sessão e permissão autorizarem | Inferir qualidade de todas as métricas |
| OBD desconecta | Publicar capacidade limitada e preservar último estado com idade | Fabricar leitura ou reconectar infinitamente |

## Protocolo OBD: limite explícito

O termo “OBD-II Bluetooth” é a decisão de produto. O perfil Bluetooth real (por exemplo, clássico/RFCOMM ou outro), comandos aceitos, identificação do adaptador, compatibilidade simultânea com o rádio, timeouts e PIDs pertencem à Fase 4. Este documento não classifica um adaptador ainda não testado como SPP compatível.

## Ensaios necessários

1. Identificar telefone, versão Android, rádio e adaptador OBD (OPEN-003 e OPEN-006).
2. Parear ambos e confirmar coexistência de áudio no rádio e comunicação OBD durante uma sessão real.
3. Testar permissão concedida, negada e revogada para conexão e, se houver configuração por descoberta, para scan.
4. Testar rádio/OBD conectando e desconectando com app em primeiro plano, segundo plano e após morte de processo.
5. Medir falha, timeout e consumo antes de fixar política de reconexão.

## Referências

- [Bluetooth permissions — Android Developers](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions)
- [Implicit broadcast exceptions — Android Developers](https://developer.android.com/develop/background-work/background-tasks/broadcasts/broadcast-exceptions)
- [Foreground service types — Android Developers](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Foreground service](ForegroundService.md) · [Lifecycle](Lifecycle.md) · [OPEN-003, OPEN-004, OPEN-006, OPEN-007](../../TODO_ARCHITECTURE.md)
