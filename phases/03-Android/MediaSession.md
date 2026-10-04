---
phase: 3
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Mídia, controles e espectro

## Objetivo

Delimitar a integração Android necessária para cumprir nome de faixa, artista, controles grandes e espectro musical verdadeiro na Home (DEC-007, DEC-010, DEC-015 e DEC-016), sem supor que todo player externo exponha comandos, metadados ou áudio analisável.

## Contrato de mídia para a UI

| Informação/ação | Estado que a UI pode receber | O que não pode ser assumido |
| --- | --- | --- |
| faixa e artista | disponível, indisponível, desatualizado | que Spotify ou outro player sempre publica metadados acessíveis |
| pausar, voltar, avançar | executado, recusado, não suportado | que o aplicativo controla qualquer player instalado |
| reprodução | reproduzindo, pausada, desconhecida | que estado do rádio representa estado do player |
| bandas do espectro | disponíveis, sem sinal, acesso negado, não suportado | que telemetria altera sua altura |

O estado visual derivado de Driver Intent pode colorir o espectro de forma gradual (DEC-017), mas o adaptador de mídia é a única origem de amplitude/frequência das barras. Óleo e coolant não entram em Driver Intent (DEC-021).

## MediaSession não é acesso universal

`MediaSessionService` é apropriado quando o próprio app possui uma sessão de mídia e precisa mantê-la acessível por controladores. A decisão atual descreve controle e apresentação de música no telefone, não define o Driving Companion como player nem dá acesso garantido às sessões de aplicativos de terceiros.

Antes de escolher uma API, o protótipo deve verificar no player efetivamente usado: metadados, comandos de transporte, estados de erro, comportamento com Bluetooth do rádio e o que acontece ao trocar de aplicativo. Caso não haja integração suportada, a Home precisa degradar para um estado explicativo, sem rótulos inventados nem controles que aparentem funcionar.

## Espectro: evidência e restrição

`android.media.audiofx.Visualizer` pode fornecer waveform/FFT de qualidade parcial/baixa e requer `RECORD_AUDIO`. Para o mix de saída global (session 0), a referência Android também exige `MODIFY_AUDIO_SETTINGS`. Esses fatos não demonstram que a captura do áudio de outro aplicativo funcionará no telefone, na versão Android ou com o player escolhido; eles definem uma hipótese de experimento.

Se o visualizador for usado, deve ativar captura apenas durante uma superfície que a utiliza, respeitar a taxa suportada, desabilitar e liberar o recurso quando não usado. O espectro não deve levar o aplicativo a manter CPU, microfone ou serviço ativos apenas para decorar uma tela em segundo plano.

## Sequência de validação

1. Verificar separadamente metadados, cada comando e estado de reprodução do player escolhido.
2. Verificar o espectro com áudio local e com a rota Bluetooth do rádio.
3. Ensaiar permissões `RECORD_AUDIO` concedida, negada e revogada; não pedir a permissão antes de o usuário escolher habilitar o espectro real.
4. Medir uso de CPU/bateria com o espectro visível e fora da Home.
5. Definir fallback visual somente após o teste: não é permitido substituir “espectro musical verdadeiro” por barras guiadas por telemetria.

## Referências

- [MediaSessionService — AndroidX](https://developer.android.com/reference/androidx/media3/session/MediaSessionService)
- [Visualizer — Android Developers](https://developer.android.com/reference/android/media/audiofx/Visualizer)
- [Permissions](Permissions.md) · [Power management](PowerManagement.md) · [OPEN-005](../../TODO_ARCHITECTURE.md)
