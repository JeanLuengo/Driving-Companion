---
phase: 4
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Arquitetura de aquisição OBD

## Objetivo

Definir as fronteiras de uma aquisição de telemetria OBD-II Bluetooth (DEC-005) que complemente o painel original (DEC-003), sem presumir protocolo do adaptador, sinais suportados ou uso direto de hardware pela interface.

## Fluxo lógico

```mermaid
flowchart LR
  S[demanda de sessão/diagnóstico] --> Q[scheduler de aquisição]
  Q --> T[transporte do adaptador]
  T --> R[resposta bruta]
  R --> D[decodificação e qualificação]
  D --> M[métrica com valor, unidade, idade e qualidade]
  M --> I[Driver Intent]
  M --> H[Health]
  M --> UI[UI]
  M --> P[histórico]
```

O diagrama descreve responsabilidades, não classes ou bibliotecas. A UI solicita uma intenção, como abrir diagnóstico; ela não envia comandos OBD, interpreta uma resposta ou substitui uma leitura ausente.

## Fronteiras

| Parte | Responsabilidade | Não pode fazer |
| --- | --- | --- |
| Scheduler | ordenar demanda e limitar trabalho | declarar que um sinal existe |
| Transporte | abrir/fechar o canal e trocar bytes | calcular Health, tema ou score |
| Decodificação | converter resposta aceita em leitura candidata | fabricar unidade, valor ou suporte |
| Qualificação | informar validade, idade, origem e falha | esconder ausência como zero |
| Métricas | expor estado tipado a consumidores | acoplar-se à Activity/UI |
| Domínio | interpretar métricas disponíveis | afirmar diagnóstico mecânico sem evidência |

## Invariantes

- Uma resposta de adaptador não é automaticamente uma métrica válida.
- Uma métrica desejada não é automaticamente suportada pelo veículo.
- Health e Driver Intent consomem somente métricas qualificadas; óleo e coolant continuam excluídos de Driver Intent (DEC-021).
- Falha de transporte e ausência de sinal são estados diferentes.
- Diagnóstico completo aumenta a demanda por consultas apenas enquanto solicitado (DEC-025).

## Estados da capacidade OBD

`nãoConfigurado`, `semPermissão`, `prontoParaConectar`, `conectando`, `conectadoSemPerfil`, `capacidadeParcial`, `adquirindo`, `degradado` e `desconectado` são estados conceituais. Os tipos concretos e os requisitos mínimos de uma sessão ativa continuam OPEN-002; a identificação do adaptador e seu perfil continuam OPEN-006.

## Referências

[Arquitetura da Fase 2](../02-Architecture/Architecture.md) · [Bluetooth da Fase 3](../03-Android/Bluetooth.md) · [Capacidade do adaptador](AdapterCapability.md) · [OPEN-006–008](../../TODO_ARCHITECTURE.md)
