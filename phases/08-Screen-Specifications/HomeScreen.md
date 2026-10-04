---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Home / música

## Estrutura obrigatória

De cima para baixo: Energy Bar; espectro enorme; título/artista e controles grandes; manômetros de boost, óleo e bateria; menu rápido (DEC-007–011). Velocidade e RPM não aparecem na Home.

## Estados e ações

| Bloco | Estado útil | Estado limitado | Ação |
| --- | --- | --- | --- |
| Energy Bar | Intent qualificado | intenção indisponível, sem valor baixo falso | nenhuma ação primária |
| espectro | bandas de áudio | permissão/sinal/análise indisponível | habilitar/revisar capacidade fora da direção |
| mídia | faixa/artista e comandos suportados | metadado ou comando indisponível | pausar, voltar, avançar |
| gauges | valor, unidade e atualidade | ausente, obsoleto, não suportado ou conexão falhou | abrir área pertinente/diagnóstico |
| menu rápido | áreas disponíveis | destino externo ausente | navegar |

## Regras de interação

Controles devem ser acionáveis em uma olhada; nada abre diálogo longo durante a condução. Falha parcial não derruba a Home: cada capacidade degrada separadamente. Health sério usa aviso próprio; não recolore a semântica de Driver Intent nem altera o espectro.

## Aceitação

- Ordem e protagonismo musical preservados.
- Telemetria não altera altura das barras.
- Três gauges nunca mostram zero como fallback.
- Player sem comando não exibe confirmação falsa.
- Home continua utilizável com OBD, áudio ou mídia parcialmente indisponíveis.

## Referências
[Design System](../07-Design-System/README.md) · [Áudio](../05-Engines/AudioEngine.md) · [OPEN-005–009, OPEN-017](../../TODO_ARCHITECTURE.md)
