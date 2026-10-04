---
phase: 7
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Manômetros

## Objetivo

Especificar os três instrumentos da Home: boost, temperatura de óleo e tensão de bateria, com ponteiro e valor menor no centro (DEC-011), sem prometer que OBD fornece nenhum deles.

| Estado de dado | Regra de apresentação |
| --- | --- |
| válido | ponteiro e valor com unidade, dentro de escala futura |
| obsoleto | idade/limite explícitos; não parecer leitura atual |
| ausente/não suportado | estado discreto e explicação; nunca zero/ponteiro neutro falso |
| transporte falhou | informar conexão limitada, sem diagnosticar veículo |

Escalas, faixas, unidades exibidas, animação de ponteiro e fallback visual dependem de perfil OBD e OPEN-006–008/017. Gauge não é diagnóstico profissional e não compete com painel do carro.

## Referências
[Catálogo OBD](../04-OBD/SignalCatalog.md) · [Qualidade](../04-OBD/DataQuality.md) · [OPEN-006–008, OPEN-017](../../TODO_ARCHITECTURE.md)
