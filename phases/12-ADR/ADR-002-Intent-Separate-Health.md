# ADR-002 — Driver Intent separado de Health

Status: aceito. Data: 2026-09-08. Autoridade: DEC-021.

## Decisão

Driver Intent representa exigência momentânea; Health representa condição do veículo. Óleo e coolant não entram em Driver Intent.

## Consequências

Contratos, testes e UI preservam estados independentes. Health/alerta não controla a paleta de intenção; fórmula e limiares seguem pendentes.
