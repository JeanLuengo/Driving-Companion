# Validação — clusters Android compactos

**Snapshot histórico da 0.1.4, às 12:15.** Os termos “atual” abaixo referem-se a esse horário. A versão instalada agora é 0.1.6; novos builds reutilizam os caminhos dos APKs, portanto o hash 0.1.4 não descreve o APK atual. Diagnóstico, suavização e nova validação dos quatro layouts/orientações: [DIAGNOSTICS_AND_MOTION_VALIDATION.md](DIAGNOSTICS_AND_MOTION_VALIDATION.md).

Registro: 2026-10-01, 12:15 America/Sao_Paulo. Aparelho POCO X7 Pro, Android 16/API 36, fonte do sistema 1.0 na inspeção. Escopo: UI nativa e protocolo simulado; não veículo/Bluetooth/iOS. A 0.1.4 está instalada, seus quatro layouts/orientações foram conferidos e a simulação estava conectada na última inspeção às 12:14.

## Artefato e testes

- APK realDebug: `android-app/app/build/outputs/apk/real/debug/app-real-debug.apk`; versão `0.1.4-prototype`, versionCode 5.
- SHA-256 local **e instalado**: `b9ca6d37d2d9070bdfcbfbd5ab119d3bee6590d95e2b51522c265000e03f16ca`. O caminho de `base.apk` foi obtido por `pm path` antes da comparação.
- `adb install -r`: Success. `dumpsys package` confirmou versionCode 5/versionName 0.1.4. `am start -W` confirmou lançamento COLD com Status ok. Não foi necessário reinstalar manualmente por Downloads.
- JDK 17; real/demo unit tests/build/lint e realRelease passaram na última invocação (BUILD SUCCESSFUL, 27 s). XML: real 74 casos, 73 passaram, 1 skip, 0 falhas/erros; demo 73 casos, todos passaram. Car/engineoff passaram com portas 35002/35001; gateway fixo 35000 pulou por reserva para o aparelho.
- `ClusterLayoutTest`: 5 casos, incluindo sete viewports nos dois modos, IDs/fallback/alternância e dimensões inválidas. `DialSizingTest`: 5 casos, com 72 combinações de diâmetro/texto/font scale. Isto valida cálculos, não pixels ou legibilidade em todos os dispositivos.
- `TelemetryRenderTimeTest`: 4 casos, cobrindo emissão entre ticks, envelhecimento de cache, amostra realmente futura e relógio sem regressão/entradas negativas.
- `aapt dump permissions` do realRelease atual não contém INTERNET. Nenhuma nova permissão foi adicionada pela UI.

## Verificação física atual — versão 0.1.4

Os quatro checks estruturais passaram, e os quatro PNGs foram inspecionados: cinco instrumentos visíveis sem scroll, números contidos nos mostradores, marcações inferiores do RPM sem máscara do hub central e BOOST/status externos. Espaçamento compacto e RPM dominante seguem a organização pedida; retrato adapta o arranjo, não copia a proporção horizontal das fotografias.

| Modelo/orientação | PNG e XML de mesmo nome | Resultado |
| --- | --- | --- |
| Central / retrato | `poco-central-portrait-live-v014.png` / `.xml` | PASS estrutural + inspeção visual |
| Central / paisagem | `poco-central-landscape-live-v014.png` / `.xml` | PASS estrutural + inspeção visual |
| 5 círculos / retrato | `poco-five-portrait-live-v014.png` / `.xml` | PASS estrutural + inspeção visual |
| 5 círculos / paisagem | `poco-five-landscape-live-v014.png` / `.xml` | PASS estrutural + inspeção visual |

- Seletor e rotação funcionaram por teclado, sem toque do usuário. A escolha 5 círculos permaneceu após `am force-stop` e lançamento COLD; a sessão passou corretamente a parada/sem leitura, sem números antigos inventados. O simulador foi reconectado depois.
- `poco-five-landscape-after-restart-v014.png` / `.xml`: PASS estrutural e inspeção visual depois desse reinício; RPM zero aparece como valor medido, não como falta de dados.
- `poco-five-landscape-final-v014.png` / `.xml`: PASS estrutural e inspeção visual na sessão final, com contexto Relógio e leituras simuladas ao vivo. O layout escolhido pelo usuário foi mantido.
- Handshake ELM v1.5, banner de simulação e leituras ao vivo foram observados. Óleo/ambiente continuam “Não suportado”; não foram substituídos por valores fictícios. Combustível foi 67% no cenário.
- Dez inspeções seriais entre 11:59:19 e 11:59:44 não exibiram leitura inválida/antiga; RPM e velocidade variaram, incluindo RPM zero. Tabela/método/limites em `poco-v014-telemetry-observation.md`. Isso não é monitoramento contínuo, medição de cadência ou prova de ausência geral de erros.
- Não foi repetido o ciclo completo de espectro/Spotify nesta versão. Esta verificação não muda o limite de captura: mixagem de saída do dispositivo, sem isolamento Spotify-only.

## Histórico físico — versão 0.1.3

- A 0.1.3 foi instalada e seu versionCode 4 confirmado. O SHA-256 local daquela versão era `2dd75f86bb3c88617c39a7bd58b61229863706875f62b88ff68977499fe16900`; não foi comparado com o instalado. As evidências abaixo são anteriores à 0.1.4.
- Navegação por teclado confirmou Performance selecionado; seletor Central/5 círculos e botões Horizontal/Vertical foram acionados sem toque do usuário. A escolha 5 círculos permaneceu após a atualização 0.1.2 → 0.1.3. Isso não substitui um teste explícito de force-stop/reinício.
- O script `scripts/android-cluster-evidence.sh` verificou cinco instrumentos únicos, círculos dentro dos bounds do painel, dimensões quadradas e zero nós scrollable. Os PNGs também foram inspecionados, revelando defeitos descritos abaixo; PASS estrutural não significa aceite visual final.

| Modelo/orientação | PNG e XML de mesmo nome | Resultado estrutural |
| --- | --- | --- |
| Central / retrato | `poco-central-portrait-live-v013.png` / `.xml` | PASS: cinco instrumentos, bounds, sem scroll |
| Central / paisagem | `poco-central-landscape-live-v013.png` / `.xml` | PASS: cinco instrumentos, bounds, sem scroll |
| 5 círculos / retrato | `poco-five-portrait-live-v013.png` / `.xml` | PASS: cinco instrumentos, bounds, sem scroll |
| 5 círculos / paisagem | `poco-five-landscape-live-v013.png` / `.xml` | PASS: cinco instrumentos, bounds, sem scroll |

- Handshake ELM v1.5 e leituras simuladas ao vivo foram observados: RPM/velocidade variáveis, combustível 67%, temperatura do arrefecimento variável e óleo/ambiente não suportados. A UI mostra explicitamente SIMULAÇÃO OBD; não há evidência de ECU física.
- O player estava marcado PLAYING durante os testes com o widget HyperOS compacto, sem encobrir os instrumentos. Isso não confirma áudio audível nem constitui novo ciclo de espectro playing/paused/resumed. O ciclo completo histórico permanece em `VALIDACAO_CP0A.md`.
- Imagens `poco-performance-*-simulator.png`, `poco-central-landscape-inactive.png` e `poco-central-portrait.png` pertencem a versões/estados anteriores. Não usá-las como aceite da versão atual.

## Correções finais — 0.1.4 conferida no POCO

- O hub central da 0.1.3 mascarava parcialmente as marcações inferiores 0/10 do RPM. A 0.1.4 reduz o hub a 48% do diâmetro real desenhado, dimensiona tipografia/padding pelo gauge efetivo e coloca BOOST/status fora do círculo. Os captions menores reservam espaço para o status. Build/testes geométricos passam; novos PNGs do aparelho confirmam o ajuste nos quatro arranjos. Uma agulha pode cruzar a sua marca de escala, como num instrumento analógico; o hub não mascara os rótulos.
- A UI usava o último tick de 500 ms como “agora”; uma emissão nova podia ter timestamp posterior ao tick e aparecer falsamente como “Leitura inválida”. A 0.1.4 obtém o relógio monotônico atual depois do snapshot. O teste reproduz a falha antiga e confirma RPM medido zero/velocidade 41 com a correção; dados realmente futuros e antigos continuam rejeitados.
- Não há causa demonstrada no payload do emulador para esse defeito de relógio. O decoder estrito, a rejeição de frames conflitantes e a qualificação de dados não foram afrouxados.

## Estado operacional e interrupção anterior

- Às 11:40, o USB estava ausente após instalação/metadados/hash confirmados. Essa interrupção foi superada quando o usuário reconectou. Foi fechado somente o painel de atalhos que cobria o app, sem alterar permissões/configurações do sistema.
- Emulador principal `car` continua no mesmo PID 9895, em `127.0.0.1:35000`, sem reinício. Reverse foi restabelecido; às 11:59:44 `lsof` confirmou conexão TCP estabelecida com o POCO. O app foi deixado em Performance / 5 círculos / paisagem. Preserve processo/túnel e não conectar o OBDII físico.
- Durante o registro, uma sessão encerrou e a UI mostrou READY/Desconectado, sem mensagem de timeout; o emulador/USB continuaram ativos. A causa exata não foi capturada. A conexão debug pode encerrar quando o app sai de primeiro plano; não interpretar este teste como prova de estabilidade contínua. Uma tentativa de reconectar recusou Enter porque os bounds mudaram. O usuário informou conexão manual; às 12:14, banner SIMULAÇÃO, leituras e TCP ESTABLISHED foram confirmados, sem iniciar outra sessão. O emulador não foi reiniciado.
- Limite consultado às 12:14: 76% usados / 24% disponíveis na janela de 5 h. A parada solicitada é em 90% usados / 10% disponíveis; uso compartilhado com outros chats. O marco de UI não é conclusão do projeto nem parada por orçamento.

## Checks mais amplos ainda abertos

1. Dispositivos menores, escalas de fonte variadas, acessibilidade/TalkBack e avaliação de distração; não alterar configurações globais do telefone sem combinar com o usuário.
2. Paridade/funcionalidade das outras telas e ciclo completo de espectro playing/paused/resumed na versão atual. Controles/metadados de mídia reais e iOS continuam abertos no roadmap.
3. Falhas, reconexão, lifecycle longo e hardware conhecido; os testes atuais não exercitam Bluetooth nem ECU física. Não tentar o adaptador físico durante esta simulação.
4. Para repetir os checks locais: confirmar dispositivo/reverse, conectar em Mais → Config., selecionar Performance e capturar com tags novas. Não reiniciar o emulador principal sem necessidade comprovada; conservar evidências anteriores.

CP-5 continua parcial; não concluir projeto, música/Spotify, hardware ou compatibilidade geral com estes testes.
