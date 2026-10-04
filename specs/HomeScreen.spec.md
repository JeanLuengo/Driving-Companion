> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Spec — Home Screen

## Objetivo

Oferecer leitura musical dominante e telemetria complementar, sem replicar o painel OEM.

## Layout

- espectro de frequência grande, vertical e semanticamente ordenado;
- metadados de mídia e controles compatíveis;
- até três instrumentos secundários: boost, óleo e bateria, somente se disponíveis;
- indicação discreta de conexão/estado degradado.

## Estados

`active`, `mediaPaused`, `obdUnavailable`, `noFft`, `criticalHealthEvent`. A indisponibilidade de um PID remove/substitui somente seu instrumento; não invalida a Home.

## Critérios de aceitação

- altura das barras nunca reage a telemetria do veículo;
- velocidade e RPM não aparecem como gauges principais;
- nenhuma animação contínua é iniciada quando não há reprodução;
- dados críticos não são escondidos pela paleta visual.
