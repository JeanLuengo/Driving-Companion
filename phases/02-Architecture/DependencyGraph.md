---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Grafo de dependências

## Objetivo

Explicitar o sentido permitido de dependência. O grafo impede que detalhes de infraestrutura atravessem para a interface e que domínios independentes passem a se controlar mutuamente.

```mermaid
flowchart BT
  PLATFORM[Platform adapters] --> SESSION[Session]
  PLATFORM --> MEDIA[Media/Audio]
  PLATFORM --> OBD[OBD acquisition]
  OBD --> METRICS[Metrics]
  METRICS --> INTENT[Driver Intent]
  METRICS --> HEALTH[Health]
  METRICS --> RULES[Rules]
  HEALTH --> RULES
  INTENT --> THEME[Theme]
  MEDIA --> THEME
  RULES --> HISTORY[History]
  SESSION --> UI[Compose UI]
  MEDIA --> UI
  METRICS --> UI
  INTENT --> UI
  HEALTH --> UI
  THEME --> UI
  HISTORY --> UI
```

A direção do grafo indica “pode depender de”. Ela não obriga cada aresta a virar importação de código.

## Regras

| Origem | Pode depender de | Não pode depender de |
| --- | --- | --- |
| UI | contratos de estado e intenções | adaptador OBD, consulta de PID, banco concreto |
| Theme | intenção/áudio já derivados | OBD, Health como paleta de intenção |
| Driver Intent | métricas permitidas | oil/coolant, UI, histórico |
| Health | métricas/contexto | Theme, controles visuais da Home |
| Rules | estados de domínio e métricas | widgets e player concreto |
| History | ocorrências/registros | UI concreta, transporte OBD |
| Aquisição | plataforma/transporte | texto de diagnóstico, Theme, Compose |
| Session | capacidades da plataforma | fórmula de Health ou Driver Intent |

## Efeitos nas mudanças

- Novo PID: entra por Aquisição/Metrics; não é adicionado diretamente à Home.
- Novo insight de Health: usa estado de Health/Regras; não altera Driver Intent.
- Novo componente visual: consome contrato de estado; não abre socket.
- Nova forma de persistência: fica atrás do Repository/History.
- Troca de player: afeta Media/Audio; não altera a semântica musical da Home.

## Dependências de build

Módulos Gradle, DI, escopo de processo e configuração de testes não foram decididos. A Fase 11 poderá propor convenções de repositório; uma futura ADR registra qualquer escolha efetiva.

## Critérios de revisão

O grafo deve continuar válido quando o OBD estiver ausente, quando a mídia estiver indisponível e quando o histórico for apagado pelo usuário. Uma nova dependência que atravesse a tabela exige justificativa e atualização documental.

## Referências

[Arquitetura](Architecture.md) · [Comunicação](ModuleCommunication.md) · [Providers](Providers.md)
