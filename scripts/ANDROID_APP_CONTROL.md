# Controle do app Android via ADB

`android-app-control.sh` permite consultar a tela e ativar alvos de uma whitelist usando foco de teclado verificado pela árvore UIAutomator.

```sh
bash scripts/android-app-control.sh status
bash scripts/android-app-control.sh navigate 'Mais'
bash scripts/android-app-control.sh navigate 'Diagnóstico'
bash scripts/android-app-control.sh click 'Executar consulta'
bash scripts/android-app-control.sh navigate 'Configurações'
bash scripts/android-app-control.sh click 'Conectar simulador OBD'
bash scripts/android-app-control.sh navigate 'Performance'
bash scripts/android-app-control.sh click 'Layout: Central'
```

Com mais de um dispositivo conectado, defina `ANDROID_SERIAL` para selecionar explicitamente o autorizado. Sem essa variável, o script exige exatamente um dispositivo autorizado. O app `com.example.drivingcompanion` deve estar em primeiro plano durante a operação.

Destinos permitidos: `Home`, `Música`, `Navegação`, `Performance`, `Mais`, `Configurações`, `Diagnóstico`, `Saúde` e `Economia`. Destinos secundários exigem primeiro navegar para Mais; a validação requer heading conhecido (`Configurações`, `Scanner OBD-II`, `SAÚDE`, `ECONOMIA`) e Mais selecionado. Ações permitidas: `Conectar simulador OBD`, `Desconectar simulador`, `Executar consulta`, `Horizontal`, `Vertical`, `Layout: Central` e `Layout: 5 círculos`.

O texto precisa ser único no pacote do app, com nó clicável/focusable/habilitado e bounds válidos. O script avança no máximo 32 Tabs e revalida Activity/janela antes de cada evento; Enter só depois de confirmar novamente alvo/bounds/foco/foreground. Navegação confirma seleção/heading esperado. `click` lista os textos após enviar ação; não comprova conclusão da conexão/consulta ou resultado do domínio. Mais só é no-op com heading `MAIS`, não apenas por seleção da aba.

`Executar consulta` é ação somente leitura disponível quando a tela expõe o botão habilitado com conexão real ativa e sem consulta em andamento. Consulta apenas MIL e DTCs de emissões confirmados; veja os limites em `../MANUTENCAO.md`. No modo demo o scanner real não fica disponível. O script continua exigindo app em primeiro plano e janela focada do Driving Companion para toda ação.

O script não toca coordenadas, não seleciona “Desconectar adaptador”, não conecta adaptadores físicos e não concede permissões, altera app-ops ou interage com diálogos do sistema. `status` imprime os textos observados (até 80 linhas) e deriva a orientação do atributo `/hierarchy/@rotation`: 0/2 retrato e 1/3 paisagem. Os rótulos `Horizontal` e `Vertical` são ações, não o estado de orientação.

Limitações: precisa de `adb`, `xmllint` e de uma versão/tela do app que exponha labels e foco compatíveis com UIAutomator. Elementos inacessíveis, labels ausentes/duplicadas, layout instável ou foco não confirmado causam erro sem enviar Enter. A saída de `status` é um instantâneo acessível, não uma garantia de que textos dinâmicos ou estados internos estejam atualizados. O dump remoto usa um nome exclusivo em `/data/local/tmp`; o cleanup remove apenas esse dump e o diretório temporário privado criado por esta execução.

### Capturas de evidência — 0.1.7+

- `bash scripts/android-home-evidence.sh <tag>`: Home única, três manômetros quadrados/contidos e sem scroll.
- `bash scripts/android-cluster-evidence.sh <tag>`: cinco clusters primários, bounds/sem scroll e BOOST suplementar contido em MOTOR. Agora exige o manômetro que não existia em 0.1.6.
- `bash scripts/android-screen-evidence.sh <tag> <heading>`: tela conhecida única; aceita `MÚSICA`, `NAVEGAÇÃO`, `MAIS`, `SAÚDE`, `ECONOMIA`, `Configurações`, `Scanner OBD-II`. Permite scroll nestas telas.

São verificações somente leitura com PNG/XML locais e tags inéditas. Bounds/heading não provam ajuste dos glifos, fluxo de um botão, fluidez ou integração de serviço; inspecione pixels e exercite a ação pertinente. Nunca rode dumps simultâneos.

Atualização 0.1.6: uma tela secundária também marca a aba Mais como selecionada. `navigate Mais` só é no-op se o heading `MAIS` estiver presente; numa tela secundária reconhecida, o script verifica foreground/janela e usa BackHandler, confirmando hub e seleção antes de continuar. Isso evita confundir Configurações/Diagnóstico com o hub. Alvos desabilitados são recusados. Nos instrumentos animados, a semântica de acessibilidade expõe a última amostra qualificada, enquanto o número visível interpola; XML não comprova o movimento frame a frame. Use vídeo para esse check.

Atualização 0.1.2: a whitelist também aceita `Layout: Central` e `Layout: 5 círculos` (o rótulo é o modelo atual; clicar alterna para o outro). A proteção verifica a Activity **e a janela focada** antes de enviar eventos, recusando overlays/outros apps. Não execute dois dumps/controles UIAutomator simultaneamente. Em HyperOS, o painel expandido de mídia atualizando continuamente pode impedir o estado idle; numa validação supervisionada, a pausa temporária de Spotify liberou o dump. Não interpretar retorno de `adb input tap` como prova de clique: nesse aparelho ele não acionou a UI. Um alvo que muda de bounds é recusado; obter nova árvore após a tela estabilizar, sem usar coordenadas antigas.
