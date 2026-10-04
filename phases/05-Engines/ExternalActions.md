---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Navegação e notificações

## Objetivo

Tratar navegação e alertas como efeitos externos e condicionais. DEC-006 deseja disponibilizar Google Maps/Waze e DEC-023 exige notificação para situações sérias, mas não decide provedor, integração, texto, frequência ou garantia de entrega.

## Navegação

| Ação | Contrato |
| --- | --- |
| abrir navegação | UI solicita intenção ao adaptador de navegação |
| provedor disponível | resultado informa sucesso/recusa/indisponibilidade |
| troca de provedor | não muda estado OBD, Intent ou Health |
| app externo ausente | explicar e permitir configuração; não simular navegação interna |

Não há decisão de incorporar mapa, usar SDK, iniciar automaticamente, escolher Google Maps sobre Waze ou compartilhar telemetria com um provedor. OPEN-016 permanece aberto.

## Notificações

```mermaid
flowchart LR
  E[evento candidato] --> P[política de entrega]
  P -->|relevante e autorizado| N[notificação]
  P -->|demais casos| U[superfície no app]
```

Uma notificação requer política de gravidade, repetição, contexto, canal, consentimento Android e controles do usuário. O Driving Companion evita distrações pessoais (DEC-019); portanto, notificação não é saída padrão de qualquer insight. O canal técnico Android e permissão foram documentados na Fase 3, mas a decisão de produto OPEN-012 ainda falta.

## Casos de teste

- Provedor de navegação ausente: intenção falha de forma explicável, sem bloquear a sessão.
- Permissão de notificação negada: alerta continua disponível no aplicativo se apropriado; não há confirmação falsa de envio.
- Evento não grave: não gera interrupção enquanto a política não o autorizar.
- Evento sério com dados insuficientes: preservar incerteza e não afirmar diagnóstico.

## Referências

[Background tasks da Fase 3](../03-Android/BackgroundTasks.md) · [Driver Coach](DriverCoach.md) · [OPEN-012, OPEN-016](../../TODO_ARCHITECTURE.md)
