# Preview web local

Protótipo estático e navegável do Driving Companion para validar produto, layout, transições e fluxos antes da integração Android. Todo conteúdo automotivo, musical, de navegação, scanner e Bluetooth é simulado: esta versão não lê sensores, não se conecta ao veículo e não controla serviços externos.

## Executar

No terminal, a partir da pasta `web-preview/`:

```text
python3 -m http.server 4173
```

Abra <http://localhost:4173/> no navegador. Se uma versão anterior estiver em cache, recarregue a página ignorando o cache. Abrir `index.html` diretamente também funciona para inspeção básica, mas o servidor local é o fluxo recomendado.

## Telas disponíveis

A barra inferior mantém cinco destinos principais:

- **Home** — player compacto, analisador de espectro de 20 Hz a 20 kHz, Driving Vibe com shift lights e três instrumentos de boost, temperatura do óleo e bateria. A simulação alterna automaticamente entre Eco, Cruise, Sport e Attack, com mudanças de marcha, carga e telemetria.
- **Música** — faixa, artista, álbum, ano, duração, progresso, reprodução/pausa, anterior, próxima e fila com cinco faixas selecionáveis. O áudio é uma melodia sintética local gerada pela Web Audio API; não há Spotify ou mídia real conectada.
- **Navegação** — mapa e rota demonstrativos, próxima conversão, distância e ETA, busca de endereço, provedor pareado alternável entre Google Maps e Waze, além de controles compactos de música e leituras de boost, óleo e bateria.
- **Performance** — painel de cinco instrumentos inspirado no Porsche 911 GT3 RS: Viagem, velocímetro, conta-giros central com marcha e boost, temperaturas de óleo/água em semicírculos e combustível com odômetro/litros. Shift lights aparecem acima do conjunto, além dos tempos de aceleração.
- **Mais** — hub de acesso a Configurações e Diagnóstico; Navegação permanece somente na barra inferior.

Pelo hub **Mais**:

- **Performance** apresenta cinco instrumentos circulares e um conta-giros central de 0–10 mil RPM. As escalas crescem do canto inferior esquerdo, passam pelo topo e terminam no canto inferior direito. Viagem mostra tempo, temperatura externa, quilômetros e consumo médio; Veículo contém óleo e água; Combustível contém odômetro, tanque e litros restantes. Ponteiros, semicírculos, boost e números derivam da mesma fonte simulada.

O controle externo **Horizontal** tenta usar a orientação de tela do navegador em dispositivos compatíveis e mantém uma transformação visual de fallback no protótipo.
- **Configurações** permite editar o perfil do motorista e do veículo, exercitar estados de conexão do adaptador OBD-II, busca de dispositivo e chaves de permissões. Todos os aparelhos e protocolos mostrados são fictícios para teste de interface.

## Estado e persistência

O botão **Salvar perfil** grava **Nome**, **Veículo** e **Unidade** no `localStorage`, sob a chave `dc-profile`. O estado conectado/desconectado do dispositivo de demonstração fica em `dc-device-connected`; as chaves de Bluetooth, Localização e Mídia ficam em `dc-permissions`. Esses estados permanecem após recarregar a mesma origem e permitem testar jornadas coerentes entre as telas.

Faixa selecionada, áudio, cenário de condução, marcha, scan, busca de dispositivo, rota e telemetria são efêmeros e voltam ao padrão ao recarregar. Nenhuma credencial, dado de veículo ou informação de hardware real é armazenada.

## Ícones

A barra inferior usa SVGs próprios inspirados no vocabulário visual do Lucide: espectro de áudio, nota musical, seta GPS, tacômetro e adição. O diagnóstico usa gráfico de linha. As referências e a licença ISC constam em [ICON_LICENSES.md](ICON_LICENSES.md).

## Validação manual rápida

1. Navegue por Home, Música, Navegação, Performance e Mais.
2. Em Música, alterne reprodução, pule faixas e selecione um item da fila.
3. Em Navegação, busque um endereço, alterne entre Google Maps/Waze e confira a instrução grande de rota.
4. Em Performance, verifique os três instrumentos e os painéis de telemetria.
5. Em Mais, abra Diagnóstico e execute o scan.
6. Em Configurações, salve nome, veículo e unidade; altere as permissões e o estado da conexão; recarregue para confirmar a persistência.
7. Exercite Desconectar/Conectar e Buscar para validar os estados de teste de Bluetooth/OBD-II.

O teste automatizado dos fluxos usa Chrome headless e não requer bibliotecas externas:

```text
node e2e-check.mjs
```
