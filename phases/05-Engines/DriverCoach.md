---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Driver Coach

## Objetivo

Oferecer orientações sobre hábitos de condução com base em métricas adquiridas (DEC-023), sem transformar a Home em uma fonte de distração (DEC-019), julgar o motorista ou prescrever manutenção como certeza.

## Contrato de uma orientação

Uma orientação deve ter contexto, evidência qualificada, limite de confiança, linguagem humana, gravidade candidata e momento de entrega. Pode ser mostrada na área de Health/diagnóstico, após sessão ou por notificação quando a política futura permitir. Não deve recalcular nem interromper a experiência a cada alteração de acelerador.

## Regras de linguagem

- Dizer o que foi observado e o grau de certeza, não um diagnóstico definitivo.
- Preferir orientação curta e acionável na superfície correta.
- Não competir com música, navegação ou controles da Home durante direção normal.
- Reservar notificações para condições que a política de gravidade futura classificar como relevantes.
- Não usar exemplos da conversa como prova de que o veículo fornece aquele sensor.

## Entrada e saída

| Recebe | Publica |
| --- | --- |
| eventos candidatos, Health e contexto de sessão qualificados | insight, explicação, ação sugerida e elegibilidade de entrega |
| preferência do usuário, quando definida | silenciamento/apresentação conforme política futura |

Critérios de hábito, textos, temporalidade, repetição, silenciamento e prioridade são OPEN-011–012. O Coach não possui permissão para enviar notificação nem registrar ocorrência persistente sem as políticas das fases seguintes.

## Casos de teste

Verificar que dados limitados levam a explicação limitada, que eventos repetidos não inundam a pessoa usuária depois que deduplicação for definida, e que uma orientação não altera Theme/Intent/espectro. Ensaiar textos com dados simulados, não em condução real.

## Referências

[Rule Engine](RuleEngine.md) · [Ações externas](ExternalActions.md) · [OPEN-011–012](../../TODO_ARCHITECTURE.md)
