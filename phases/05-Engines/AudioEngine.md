---
phase: 5
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Engine de áudio

## Objetivo

Entregar o estado de música que a Home exige: faixa, artista, controles grandes quando disponíveis e espectro vertical verdadeiro de graves à esquerda a agudos à direita (DEC-007, DEC-010 e DEC-015).

## Contrato

| Saída | Origem permitida | Limite |
| --- | --- | --- |
| metadados e estado de reprodução | integração de mídia que os exponha | player externo não é garantido |
| comandos de transporte | capacidade que confirme suporte | UI recebe executado/recusado/indisponível |
| bandas do espectro | análise de áudio realmente disponível | altura vem apenas do áudio |
| disponibilidade/erro | adaptador de mídia e permissão | não esconder falha como silêncio musical |

O Engine não consulta OBD, calcula Driver Intent ou escolhe a cor de condução. Ele preserva ordem e amplitude de frequência; Theme Engine pode aplicar aparência sem mudar a semântica das bandas (DEC-016).

## Degradação

Se metadados, controle ou análise não existirem, cada uma degrada de maneira independente. Falta de espectro não permite simular barras por telemetria. Falta de controle não permite exibir botão que se passa por funcional. A Fase 3 mantém em OPEN-005 a validação por player, rota Bluetooth e API Android.

## Casos de teste de domínio

- Banda de áudio varia: somente altura/movimento da barra correspondente mudam.
- Intent/Health variam: bandas recebidas não são alteradas.
- Player não expõe avanço: ação retorna indisponível; não há falsa confirmação.
- Permissão de análise revogada: espectro fica limitado; metadados continuam se disponíveis.

## Referências

[Mídia da Fase 3](../03-Android/MediaSession.md) · [Theme Engine](ThemeEngine.md) · [OPEN-005](../../TODO_ARCHITECTURE.md)
