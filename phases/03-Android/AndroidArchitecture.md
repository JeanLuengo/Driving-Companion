---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Arquitetura Android

## Objetivo

Traduzir a [arquitetura de referência da Fase 2](../02-Architecture/Architecture.md) para fronteiras Android compatíveis com Kotlin e Jetpack Compose (DEC-020), sem escolher bibliotecas, versões mínimas do sistema ou mecanismos concretos de injeção, estado e persistência.

O telefone principal executa o aplicativo (DEC-004). O rádio VW é uma capacidade externa de áudio; o OBD-II Bluetooth é outra. A presença de um não prova a presença nem o funcionamento do outro.

## Camadas e adaptadores

```mermaid
flowchart TB
  UI[Compose UI] -->|intenção do usuário| APP[orquestração da sessão]
  APP --> DOMAIN[domínio: métricas, Intent, Health, regras]
  APP --> BT[adaptador Bluetooth]
  APP --> MEDIA[adaptador de mídia]
  APP --> LIFE[ciclo de vida, permissões e energia]
  BT --> RADIO[rádio Bluetooth]
  BT --> OBD[adaptador OBD-II]
  MEDIA --> PLAYER[player / saída disponível]
  LIFE --> ANDROID[Android]
  DOMAIN --> UI
  APP --> UI
```

| Limite | Responsabilidade | Não é responsabilidade |
| --- | --- | --- |
| Compose UI | Renderizar estado e emitir intenções | Consultar Bluetooth, iniciar serviço ou interpretar PIDs |
| Orquestração da sessão | Combinar permissões, capacidades e demanda do usuário | Decidir score de Health ou fórmula de Driver Intent |
| Adaptador Bluetooth | Descoberta/pareamento quando autorizado, conexão e estado | Definir a Home ou fingir uma leitura OBD |
| Adaptador de mídia | Expor metadados, comandos e disponibilidade real | Alterar amplitude do espectro pela condução |
| Domínio | Qualificar leituras, manter Intent separado de Health | Depender de `Activity`, `Service` ou SDK Bluetooth |
| Plataforma | Traduzir callbacks e restrições Android para estados explícitos | Abrir a UI sem uma condição permitida pelo sistema |

## Contrato de capacidade

Cada integração Android deve publicar uma capacidade observável, não um booleano implícito. O estado mínimo conceitual é:

| Estado | Significado para a UI |
| --- | --- |
| `unavailable` | hardware, app externo ou recurso não existe/não é suportado |
| `permissionRequired` | há uma ação consciente do usuário antes do uso |
| `ready` | uso pode ser solicitado, ainda sem operação ativa |
| `active` | integração está operando e deve expor qualidade/idade próprias |
| `limited` | funciona parcialmente, com explicação recuperável |
| `failed` | tentativa falhou; causa segura e próxima ação são registradas |

Essa taxonomia é uma referência de interface. Tipos Kotlin, estados detalhados, tratamento de processo morto e política de reconexão continuam em OPEN-002 e OPEN-008.

## Fluxo desejado versus limite de plataforma

DEC-006 define a experiência desejada ao conectar o rádio: preparar OBD, app de direção e mídia/navegação. Ela não concede ao aplicativo direito de abrir atividades a partir do segundo plano. Desde Android 10, inícios de atividade em background são restritos; um broadcast também não deve iniciar uma tela de maneira intrusiva. A plataforma deve, portanto, publicar `radioConnected` e permitir uma transição que o usuário confirme ou que seja comprovadamente permitida no cenário testado.

Não há nesta fase decisão para usar um receptor específico, uma automação de fabricante, Companion Device Manager, serviço permanente ou deep link de player/navegação.

## Critérios de verificação

- A UI recebe estado de capacidade, nunca uma chamada direta a Bluetooth ou OBD.
- A ausência de rádio, OBD, player ou permissão não bloqueia a Home nem cria valores de telemetria.
- Um evento Android não altera o cálculo de Health ou Driver Intent.
- A tentativa de ativação é testada com o app visível, em segundo plano e após morte de processo antes de ser tratada como capacidade do produto.

## Referências

- [Background activity launches — Android Developers](https://developer.android.com/guide/components/activities/secure-bal)
- [Lifecycle](Lifecycle.md) · [Bluetooth](Bluetooth.md) · [Background tasks](BackgroundTasks.md) · [OPEN-002–005](../../TODO_ARCHITECTURE.md)
