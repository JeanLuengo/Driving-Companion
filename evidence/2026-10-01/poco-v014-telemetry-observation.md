# Observação de UI — relógio e leituras 0.1.4

POCO X7 Pro / Android 16, `0.1.4-prototype` versionCode 5, Performance / 5 círculos / paisagem. Emulador `car` via USB/ADB, não veículo físico. Registro da saída da verificação serial em 2026-10-01.

Método: dez chamadas consecutivas de `android-app-control.sh status`, cada uma com dump UIAutomator novo e guard de janela do app. Foram exigidos painel 5 círculos, banner SIMULAÇÃO OBD, texto Via OBD e valores numéricos de RPM/velocidade. Foram contadas ocorrências de “Leitura inválida” e “Leitura antiga” no texto visível. A extração lê somente o valor numérico após o descritor de cada mostrador; não consulta a ECU diretamente nem controla o player.

| Inspeção | Horário UTC | RPM exibido | Velocidade km/h | Aviso inválido | Aviso antigo |
| --- | --- | --- | --- | --- | --- |
| 1 | 14:59:19 | 638 | 72 | 0 | 0 |
| 2 | 14:59:21 | 2441 | 41 | 0 | 0 |
| 3 | 14:59:24 | 4063 | 55 | 0 | 0 |
| 4 | 14:59:27 | 0 | 51 | 0 | 0 |
| 5 | 14:59:29 | 1298 | 92 | 0 | 0 |
| 6 | 14:59:32 | 1355 | 72 | 0 | 0 |
| 7 | 14:59:35 | 2441 | 14 | 0 | 0 |
| 8 | 14:59:38 | 4063 | 39 | 0 | 0 |
| 9 | 14:59:41 | 4209 | 68 | 0 | 0 |
| 10 | 14:59:44 | 1186 | 114 | 0 | 0 |

Resultado: processo de verificação terminou com exit 0. `lsof` ao fim confirmou o mesmo emulador PID 9895 ouvindo em 127.0.0.1:35000 e cliente ADB TCP ESTABLISHED. A inspeção 4 confirma zero medido exibido como número, não ausência de leitura.

Limites: são dez observações discretas em 25 segundos, não um log contínuo de todas as recomposições ou uma garantia de ausência de defeitos. Intervalos entre dumps não medem polling físico. Os sinais do cenário simulado não estabelecem coerência mecânica/precisão de ECU, velocidade real, Bluetooth, áudio ou compatibilidade geral. Os quatro testes unitários de `TelemetryRenderTimeTest` complementam a observação com casos de timestamp futuro real e envelhecimento que não foram provocados no aparelho.
