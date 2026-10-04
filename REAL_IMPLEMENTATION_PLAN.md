# Plano de implementação real — Driving Companion

Status: guia de execução técnica; atualizado para Android + iOS e espectro digital obrigatório.  
Atualizado: 2026-09-29.  
Autoridade funcional: [DECISIONS.md](DECISIONS.md).  
Pendências de decisão: [TODO_ARCHITECTURE.md](TODO_ARCHITECTURE.md).

> Este plano define escopo e gates; o “estado inicial” abaixo é histórico de 2026-09-29. Para implementação/evidência corrente (0.1.9 em 2026-10-01), consulte [IMPLEMENTATION_PROGRESS.md](IMPLEMENTATION_PROGRESS.md), [ROADMAP_STATUS.md](ROADMAP_STATUS.md) e [UI/reconexão](evidence/2026-10-01/UI_AND_RECONNECTION_VALIDATION.md). Build ou simulação USB não substitui aceite de Bluetooth, veículo, iOS ou release.

## 1. Objetivo

Transformar o preview web e o esqueleto Android atuais em um aplicativo Android nativo capaz de:

- iniciar e manter uma sessão de condução;
- conectar-se a um adaptador OBD-II Bluetooth;
- adquirir, qualificar e apresentar telemetria real;
- exibir mídia, navegação, desempenho, economia e diagnóstico sem substituir o painel original;
- registrar dez dias de histórico e preservar ocorrências excepcionais;
- degradar com segurança quando Bluetooth, OBD, mídia, localização ou sensores estiverem indisponíveis.

O preview web continua como referência visual e laboratório de UX. O Android segue nativo em Kotlin/Compose. O produto também precisa de uma implementação iOS, com tecnologia e aparelho de referência a confirmar.

### Mudança de escopo em 2026-09-29

DEC-033 exige Android recente e iOS. DEC-034 coloca música e espectro digital real no MVP e exclui microfone. **Gate de viabilidade CP-0A:** antes de declarar esse requisito pronto, obter amostras digitais da faixa tocada nos players exigidos em cada plataforma e verificar termos de uso. Metadados/controles não são evidência de acesso ao áudio. Se não houver API permitida para o player, o requisito fica bloqueado até uma decisão explícita do proprietário sobre a fonte ou o escopo; nenhuma animação fictícia poderá ser rotulada como espectro real.

## 2. Estado inicial

| Componente | Estado atual | Situação para produção |
| --- | --- | --- |
| Preview web | Navegável e visualmente completo | Referência; não é o runtime final |
| Android | Compila, gera APK, passa testes e lint | Esqueleto sem integrações reais |
| Bluetooth | Checagem de suporte/permissão | Falta descoberta, seleção, conexão e reconexão |
| OBD-II | Interface simulada | Falta transporte ELM327, protocolo e PIDs reais |
| Telemetria | Fixtures dinâmicas | Falta pipeline, qualidade e proveniência |
| Mídia | Simulada | Falta MediaSession e política de compatibilidade |
| Navegação | Simulada | Falta GPS e integração externa comprovada |
| Persistência | `localStorage` no preview | Falta banco Android e retenção |
| Engines | Comportamento demonstrativo | Faltam fórmulas, limites e validação por veículo |
| Entrega | Build local | Faltam CI, assinatura, distribuição e política de release |
| iOS | Ainda sem projeto nativo ou aparelho de referência | Criar app SwiftUI, validar áudio e adaptador |

## 3. Decisões já vinculantes

- Android nativo, Kotlin e Jetpack Compose.
- Suporte também a iOS (DEC-033).
- Música e espectro digital da faixa em reprodução no MVP, sem uso do microfone (DEC-034).
- Um único telefone para aplicativo, música e navegação.
- Rádio do veículo como saída de áudio Bluetooth.
- Telemetria por adaptador OBD-II Bluetooth.
- Home centrada em Energy Bar, espectro, música e três instrumentos: boost, óleo e bateria.
- Driver Intent separado de Health; óleo e coolant não alimentam Driver Intent.
- Monitoramento adaptativo e diagnóstico completo sob demanda.
- Histórico regular de dez dias e ocorrências excepcionais persistentes.
- Dados compartilhados somente por ação explícita do usuário.

Valores de SDK, bibliotecas, banco, protocolo Bluetooth, frequências, fórmulas e limites continuam provisórios até seus respectivos gates.

## 4. Sistemas e equipamentos necessários

### 4.1 Hardware mínimo

| Item | Finalidade | Critério de seleção |
| --- | --- | --- |
| Telefone Android principal | Desenvolvimento e validação real | Modelo e versão registrados; suporte ao Bluetooth usado pelo adaptador |
| iPhone de referência | Desenvolvimento e validação iOS | Modelo/versão iOS a informar; necessário para testes de áudio, Bluetooth e execução prolongada |
| Segundo Android ou emulador | Regressão e compatibilidade | Versão diferente do aparelho principal |
| Adaptador OBD-II do usuário | Transporte real de telemetria | Modelo/chip/protocolo identificados; preferir hardware confiável, não clone instável |
| Veículo de referência | Matriz de PIDs e comportamento | Modelo, ano, motor e combustível registrados |
| Rádio VW | Gatilho e áudio da experiência | Nome/endereço do dispositivo tratados como configuração local, nunca hardcoded |
| Cabo e alimentação veicular | Sessões longas e perfil de bateria | Carregamento estável e seguro |
| Computador macOS atual | Build, depuração e CI local | JDK/SDK reproduzíveis |

Opcional: adaptador OBD de bancada ou simulador ELM327 para testes sem veículo. Ele reduz risco, mas não substitui ensaio no carro.

### 4.2 Sistemas operacionais

- macOS para o ambiente de desenvolvimento atual.
- Android no dispositivo de referência, com fabricante e versão registrados no relatório de validação.
- Linux em CI é recomendado para build e testes unitários reproduzíveis.

## 5. Linguagens e tecnologias

| Camada | Tecnologia | Uso |
| --- | --- | --- |
| Aplicativo | Kotlin/JVM 17 | UI, domínio, integrações e serviços |
| Aplicativo iOS | Swift e SwiftUI, proposta técnica | UI nativa, Core Bluetooth/External Accessory, AVFoundation e lifecycle iOS |
| Interface | Jetpack Compose + Material 3 | Telas e componentes adaptativos |
| Build | Gradle Kotlin DSL | Dependências, variantes e tarefas |
| Assíncrono | Kotlin Coroutines + Flow | Streams de sessão e telemetria |
| Persistência | Room/SQLite, recomendação provisória | Histórico, ocorrências, configurações e migrações |
| Preferências | DataStore, recomendação provisória | Configurações pequenas e estado não histórico |
| Serviços Android | Foreground Service e APIs Bluetooth/Media/Location | Sessão ativa e capacidades externas |
| Serialização | Kotlinx Serialization, recomendação provisória | Snapshots e exportação versionada |
| Testes | JUnit, kotlinx-coroutines-test, AndroidX Test, Compose UI Test | Domínio, integração e interface |
| Qualidade | Android Lint, ktlint/detekt propostos | Estilo, defeitos e consistência |
| CI | GitHub Actions ou equivalente, a aprovar | Build, testes, lint e artefatos |
| Preview | HTML, CSS e JavaScript | Referência visual; não compartilhar estado com produção |

Não adicionar biblioteca OBD sem auditoria de licença, manutenção, protocolo suportado e capacidade de teste. Uma implementação pequena de transporte ELM327 pode ser preferível se as opções externas não forem confiáveis.

## 6. Software de desenvolvimento

### Obrigatório

- Android Studio compatível com o AGP adotado.
- Xcode completo e simulador iOS para o alvo iOS; as Command Line Tools isoladas não compilam um app iOS.
- JDK 17.
- Android SDK Platform 37, Build Tools 36.0.0 e Platform Tools, conforme o protótipo atual.
- Gradle Wrapper 9.6.0 incluído no projeto.
- Git.
- ADB para logs, instalação e testes no aparelho.
- Navegador moderno para consultar o preview local.

### Recomendado

- GitHub ou GitLab para repositório, revisão e CI.
- Android Profiler, Perfetto e Macrobenchmark para desempenho.
- LeakCanary apenas em builds de desenvolvimento, se aprovado.
- Scrcpy para observar o aparelho durante testes.
- ObdLink/terminal serial compatível para diagnóstico independente do adaptador.
- Ferramenta de captura de logs com sanitização de identificadores.

### Configuração provisória existente

- `compileSdk/targetSdk 37`, `minSdk 26`.
- AGP 9.4.0, Kotlin 2.3.21 e Compose BOM 2026.08.00.
- Package provisório `com.example.drivingcompanion`.

Antes do primeiro release, confirmar versões suportadas, package definitivo e política de atualização de dependências.

## 7. Arquitetura de destino

```text
Compose UI
   │ observa StateFlow / envia intents
Presentation/ViewModels
   │
Use cases e engines de domínio
   ├── Driver Intent
   ├── Health / Rules / Coach
   ├── Session orchestration
   └── Acquisition policy
   │
Repositories e contratos
   ├── TelemetryRepository
   ├── SessionRepository
   ├── HistoryRepository
   ├── MediaRepository
   └── NavigationRepository
   │
Adaptadores de plataforma
   ├── Bluetooth/ELM327/OBD
   ├── MediaSession
   ├── Location/external maps
   ├── Room/DataStore
   └── Foreground service/notifications
```

### Regras de dependência

- Domínio não importa classes Android.
- UI não conversa diretamente com Bluetooth, banco ou MediaSession.
- Leituras carregam valor, unidade, timestamp, origem, qualidade e disponibilidade.
- Engines consomem dados qualificados; valor ausente não vira zero.
- Driver Intent e Health permanecem módulos independentes.
- Eventos persistentes são versionados e idempotentes.
- Dados reais e simulados usam os mesmos contratos, com fontes distintas.

### Estrutura de módulos proposta

Começar em um único módulo `app` com pacotes bem definidos. Modularizar somente quando dependências e tempo de build justificarem.

```text
app/src/main/java/.../
  app/                 composição e navegação
  presentation/        telas, componentes e ViewModels
  domain/model/        modelos sem Android
  domain/session/      máquina de estados
  domain/engine/       intent, health, rules e coach
  data/obd/            transporte, protocolo e scheduler
  data/storage/        Room, DataStore e retenção
  platform/bluetooth/  permissões e descoberta
  platform/media/      MediaSession
  platform/location/   localização e mapas
  service/             foreground service e notificações
  diagnostics/         logs técnicos sanitizados
```

## 8. Contratos fundamentais

### 8.1 Leitura qualificada

Toda leitura deve conter:

- `signalId` estável;
- valor e unidade;
- instante de aquisição monotônico e civil;
- fonte/adaptador;
- estado `available`, `stale`, `unsupported`, `permissionDenied`, `disconnected` ou `error`;
- qualidade/confiança quando aplicável;
- identificador da sessão, sem dados pessoais desnecessários.

### 8.2 Sessão de condução

Estados mínimos propostos:

`Idle → Preparing → Connecting → Active → Degraded → Stopping → Idle`, com saída para `Failed` apenas quando nenhuma recuperação segura for possível.

Capacidades independentes:

- rádio;
- OBD;
- mídia;
- localização/navegação;
- armazenamento;
- notificações.

A perda de uma capacidade não encerra automaticamente as demais.

### 8.3 Pipeline de telemetria

```text
Bluetooth → ELM327 → parser → normalização → qualidade/cache
          → scheduler → repository → engines → UI/persistência
```

Cada estágio deve ser testável isoladamente com fixtures e relógio controlável.

### 8.4 Persistência

Entidades iniciais propostas:

- `DrivingSession`;
- `TelemetrySample` ou agregados por janela;
- `ExceptionalOccurrence`;
- `OccurrenceSnapshot`;
- `VehicleProfile`;
- `AdapterCapability`;
- `UserPreference`.

O esquema final depende de OPEN-013 a OPEN-015. Não armazenar todas as amostras brutas indefinidamente.

## 9. Plano de implementação por etapas

### Etapa 0 — Fechar o MVP e preparar o repositório

**Implementar/preparar**

- Definir o MVP 1: sessão manual, conexão OBD, três instrumentos reais, estados de falha, histórico básico e diagnóstico sob demanda.
- Incluir música e espectro digital real no MVP, sujeito ao gate de viabilidade CP-0A; Coach avançado, IA integrada e automação total pelo rádio podem ser incrementos posteriores.
- Definir package, licença, repositório, branches, revisão e política de releases.
- Registrar telefone, Android, veículo, rádio e adaptador de referência.
- Registrar iPhone e versão iOS de referência; verificar se o adaptador usa BLE ou um protocolo iOS acessível.
- Criar variantes `demo` e `real` para impedir que fixtures sejam confundidas com dados reais.

**Checkpoint CP-0**

- OPEN-001, OPEN-002, OPEN-003, OPEN-008, OPEN-020 e OPEN-021 têm decisão/evidência registrada.
- Build limpo executa por um único comando em outra máquina.
- Nenhum segredo, MAC address ou identificador pessoal está versionado.

**Checkpoint CP-0A — áudio digital e hardware nas duas plataformas**

- Android: demonstrar amostras digitais/FFT que acompanhem uma faixa-teste do player escolhido, sem microfone, com permissão e política de captura válidas. A API `Visualizer(0)` oferece FFT da mixagem de saída, não PCM isolado do Spotify; medir seu comportamento no POCO X7 Pro antes de aprovar.
- iOS: demonstrar acesso público e permitido a amostras digitais/FFT da mesma fonte externa ou registrar a incompatibilidade como bloqueio (não como aprovação do checkpoint); controle e metadados do player não bastam.
- Spotify: o SDK documenta estado/controles, não PCM/FFT. Antes de afirmar suporte ao espectro em um produto distribuível, obter esclarecimento escrito sobre a aplicabilidade da [Spotify Developer Policy, III.6 e III.13](https://developer.spotify.com/policy) ao visualizador reativo e à análise de áudio digital. Não inferir aprovação de uma prova técnica local.
- O adaptador OBD deve ter um caminho técnico comprovado em Android e iOS, ou dois modelos de referência distintos devem ser escolhidos.

Referências do gate: [Android Visualizer](https://developer.android.com/reference/android/media/audiofx/Visualizer), [Android AudioPlaybackCapture](https://developer.android.com/media/platform/av-capture), [Spotify iOS SDK](https://developer.spotify.com/documentation/ios) e [Apple ReplayKit](https://developer.apple.com/documentation/replaykit). Estas APIs não substituem a prova em aparelho com o player escolhido.

Roteiro de ensaio e campos de evidência: [VALIDACAO_CP0A.md](VALIDACAO_CP0A.md).

### Etapa 1 — Fundação arquitetural e estado de sessão

**Implementar**

- Modelos de capacidade e leitura qualificada.
- Máquina de estados da sessão.
- Repositories e gateways por interface.
- Coroutines/Flow com cancelamento estruturado.
- Injeção de dependências; começar manualmente ou escolher framework por ADR.
- ViewModels e navegação Compose para as áreas existentes.

**Checkpoint CP-1**

- Testes cobrem transições, cancelamento, reconexão e falhas parciais.
- O modo demo percorre todas as telas usando os contratos de produção.
- Nenhuma classe de domínio depende de Android.

### Etapa 2 — Bluetooth e transporte OBD-II

**Implementar**

- Fluxo de permissão por versão Android.
- Inventário de dispositivos pareados e seleção explícita.
- Conexão Bluetooth compatível com o adaptador comprovado.
- Transporte serial, timeouts, framing, fila de comandos e encerramento seguro.
- Handshake ELM327 e identificação do protocolo.
- Backoff limitado e reconexão observável.

**Checkpoint CP-2 — bancada**

- Conecta e desconecta 20 vezes sem travar ou vazar recursos.
- Recupera perda breve e encerra tentativas após o limite definido.
- Logs não expõem endereços completos nem dados sensíveis.
- Permissão negada produz estado utilizável e instrução clara.

**Checkpoint CP-2B — veículo parado**

- Adaptador e veículo identificados.
- Protocolo e comandos suportados registrados.
- Ignição desligada, motor desligado e motor ligado foram testados com segurança.

### Etapa 3 — Catálogo de sinais e aquisição adaptativa

**Implementar**

- Descoberta de PIDs suportados.
- Parser e normalização de RPM, MAP/boost candidato, tensão, temperaturas e demais sinais comprovados.
- Catálogo por veículo/adaptador com `supported`, `unsupported` e `unknown`.
- Scheduler com prioridades: essenciais recorrentes, contexto e diagnóstico sob demanda.
- Cache com idade, qualidade, timeout e proveniência.
- Política explícita para ausência de temperatura do óleo ou boost.

**Checkpoint CP-3**

- Fixtures cobrem resposta válida, `NO DATA`, erro, frame parcial e valor fora de faixa.
- A interface nunca mostra zero como substituto de dado ausente.
- Frequência real e latência são medidas, não presumidas.
- Os três instrumentos da Home só aparecem como reais quando o sinal é comprovado.

### Etapa 4 — Serviço de condução e lifecycle Android

**Implementar**

- Foreground Service apenas durante sessão ativa, com tipo/permissões compatíveis.
- Notificação persistente da sessão com ação de encerrar.
- Retomada/degradação após app em background, tela apagada e processo recriado.
- Gatilho pelo rádio tratado primeiro como sugestão/entrada de sessão; automação total somente após validação das restrições Android.
- Política de energia e encerramento do socket.

**Checkpoint CP-4**

- Sessão de 60 minutos com tela alternando entre ligada/apagada.
- Desligar Bluetooth, remover OBD e encerrar o app produz estados previsíveis.
- Nenhum trabalho contínuo permanece após “Encerrar sessão”.
- Notificação respeita o princípio de baixa distração.

### Etapa 5 — UI Compose real e paridade com o mockup

**Implementar**

- Home na hierarquia definida por DEC-008.
- Instrumentos Compose com dados qualificados e estados indisponíveis.
- Performance, economia, diagnóstico, música, navegação e configurações.
- Modo retrato/paisagem decidido por tela e uso real.
- Tamanhos de toque, contraste, TalkBack e redução de movimento.
- Separação visual inequívoca entre dado real, estimado e simulado.

**Checkpoint CP-5**

- Comparação visual com o preview em aparelho físico.
- Compose UI Tests para navegação e estados crítico, vazio, stale e desconectado.
- Auditoria de contraste e uso com uma mão.
- Nenhuma informação exige leitura prolongada durante condução.

### Etapa 6 — Mídia, espectro e navegação

**Implementar mídia**

- Priorizar, provisoriamente, [Spotify App Remote no Android](https://developer.spotify.com/documentation/android) e [no iOS](https://developer.spotify.com/documentation/ios) para metadados/comandos: registrar Client ID, Redirect URI, app Spotify instalado, autorização do usuário, lifecycle e falhas. Esses SDKs não fornecem PCM/FFT.
- Usar MediaSession/NotificationListener no Android para outros players somente após avaliação de capacidade, privacidade e consentimento explícito: o acesso a notificações é mais amplo que o controle de música. Nenhum botão de mídia deve aparentar estar funcional antes de uma integração real.
- Definir metadados e comandos de reprodução com fallback por player, sem confundir esse canal com a captura digital exigida para o espectro.
- Espectro real somente a partir de amostras digitais/FFT relacionadas à faixa tocada, sem microfone; obter evidência por player/plataforma. A ausência de uma captura digital permitida mantém o requisito DEC-034 aberto.

**Implementar navegação**

- Localização com permissão contextual.
- Abertura segura de Google Maps/Waze por intent/deep link como primeiro incremento.
- Navegação embutida somente após decisão de produto, licença e custo.

**Checkpoint CP-6**

- Matriz de compatibilidade com ao menos os players escolhidos.
- FFT/espectro validado contra sinal de teste conhecido, com frequências em ordem e sem dependência da telemetria.
- Música continua funcionando quando OBD falha e vice-versa.
- Destino é confirmado antes de sair para o provedor externo.
- Sem localização contínua quando não houver sessão/rota ativa.

### Etapa 7 — Engines de domínio

**Implementar**

- Driver Intent com entradas aprovadas, normalização e suavização.
- Theme Engine para cor gradual, sem modificar amplitude do áudio.
- Eficiência separando estado momentâneo de histórico.
- Health e Rule Engine com evidência, incerteza e explicação.
- Coach e alertas limitados por gravidade, repetição e contexto.

**Checkpoint CP-7**

- Fórmulas e limites estão em configuração versionada e documentada.
- Testes de propriedades garantem faixas, monotonicidade e separação Intent/Health.
- Nenhum alerta mecânico é apresentado como diagnóstico definitivo sem evidência.
- Regras são validadas com dados gravados e revisão humana.

### Etapa 8 — Persistência, retenção e exportação

**Implementar**

- Room com migrações testadas e DataStore para preferências.
- Agregação/amostragem para controlar volume.
- Limpeza automática do histórico regular de dez dias.
- Ocorrências excepcionais com snapshot, motivo, integridade e exclusão explícita.
- Exportação versionada e sanitizada para arquivo local compartilhável.
- Tela para revisar e apagar dados.

**Checkpoint CP-8**

- Teste com relógio simulado confirma exatamente o corte aprovado.
- Migração preserva dados e rollback é documentado.
- Limite de armazenamento é medido em sessão prolongada.
- Exportação não inclui identificadores não necessários.
- Compartilhamento exige ação explícita e mostra o conteúdo antes do envio.

### Etapa 9 — Performance, segurança e release piloto

**Implementar/preparar**

- Métricas de CPU, memória, bateria, renderização, banco e latência OBD.
- Macrobenchmarks dos fluxos críticos.
- Testes de sessão longa e reconexão repetida.
- Threat model local: Bluetooth, arquivos exportados, logs e dados no aparelho.
- Assinatura, versionamento, changelog, backup/restore policy e canal piloto.

**Checkpoint CP-9 — candidato a piloto**

- Build release reproduzível e assinado fora do repositório.
- Zero falha crítica aberta em sessão, persistência ou privacidade.
- Orçamentos de recurso medidos e aprovados no aparelho de referência.
- Teste de estrada executado por passageiro/ambiente controlado, sem interação perigosa do motorista.
- Plano de rollback e coleta de falhas sanitizada disponível.

## 10. Estratégia de testes

| Camada | Testes | Gate |
| --- | --- | --- |
| Domínio | JUnit e property tests | Determinísticos; sem Android |
| Coroutines | Relógio e dispatcher controlados | Sem espera real ou flakiness |
| Protocolo OBD | Fixtures de bytes/comandos | Erros e frames parciais cobertos |
| Banco | Instrumentados e migração | Retenção e integridade comprovadas |
| UI Compose | Semântica, navegação e estados | Acessibilidade e falhas parciais |
| Hardware | Matriz telefone/adaptador/veículo | Evidência anexada por versão |
| E2E | Sessão completa demo e real | Reproduzível localmente e em CI onde possível |
| Performance | Macrobenchmark/Profiler/Perfetto | Dentro dos orçamentos aprovados |
| Segurança | Permissões, exportação e logs | Sem vazamento ou privilégio excessivo |

### Cenários E2E obrigatórios

1. Primeiro uso com todas as permissões negadas.
2. Seleção e conexão do adaptador.
3. Sessão ativa com leituras válidas.
4. OBD desconectado com música/navegação preservadas.
5. Dado stale/unsupported refletido sem valor fictício.
6. Diagnóstico completo sob demanda.
7. Ocorrência excepcional registrada e revisada.
8. Sessão encerrada com recursos liberados.
9. Retenção de dez dias e exclusão pelo usuário.
10. Exportação revisada pelo usuário antes de compartilhar.

## 11. CI e definição de pronto

Pipeline mínimo proposto:

1. validar Gradle Wrapper e dependências;
2. compilar `debug` e `release` sem assinatura de produção;
3. executar testes unitários;
4. executar lint e análise estática;
5. executar testes instrumentados em emulador;
6. publicar relatórios e APK de desenvolvimento como artefato interno;
7. bloquear merge quando qualquer gate obrigatório falhar.

Uma tarefa só está pronta quando:

- possui requisito/decisão rastreável;
- inclui estados de sucesso, ausência, erro e cancelamento;
- tem testes proporcionais ao risco;
- não introduz dados simulados no build real;
- atualiza documentação, changelog e matriz de compatibilidade;
- foi validada no aparelho quando depende de API/hardware Android.

## 12. Checkpoints de gestão

| Checkpoint | Resultado entregável | Dependência |
| --- | --- | --- |
| CP-0 | MVP, hardware e entrega definidos | Decisões do proprietário |
| CP-0A | Espectro digital e OBD comprovados em Android/iOS | Player, aparelho e adaptador de referência |
| CP-1 | Arquitetura e sessão testáveis | CP-0 |
| CP-2 | Bluetooth/ELM327 estável | Adaptador real |
| CP-3 | Telemetria qualificada | Veículo parado e catálogo de sinais |
| CP-4 | Serviço/lifecycle confiável | CP-2 e CP-3 |
| CP-5 | UI Compose com paridade funcional | CP-1 e contratos de dados |
| CP-6 | Mídia e navegação degradáveis | Permissões/capacidades comprovadas |
| CP-7 | Engines explicáveis | Dados reais e decisões de fórmula |
| CP-8 | Histórico e exportação seguros | Política de dados aprovada |
| CP-9 | Piloto mensurável | Todos os gates anteriores |

## 13. Riscos principais e mitigação

| Risco | Impacto | Mitigação |
| --- | --- | --- |
| Clone ELM327 instável | Dados incorretos/desconexões | Identificar hardware, timeouts e matriz de capacidade |
| PID desejado não suportado | Instrumento indisponível | Estado explícito e fonte alternativa somente se comprovada |
| Restrições Android em background | Sessão interrompida | Foreground Service e testes por versão/fabricante |
| Espectro inacessível em player externo | Home perde elemento principal | Matriz de compatibilidade e fallback honesto |
| Banco cresce demais | Bateria/armazenamento | Agregação, orçamento e retenção automática |
| Alertas distraem o motorista | Risco de segurança | Severidade, rate limit e interação mínima |
| Fórmulas parecem diagnóstico médico/mecânico definitivo | Confiança indevida | Evidência, incerteza, linguagem explicativa e validação |
| Fixture aparece como dado real | Decisão errada | Variantes `demo`/`real`, rotulagem e testes |

## 14. Próxima execução recomendada

O primeiro ciclo de implementação deve terminar em **CP-2B**, não tentar construir todo o produto:

1. registrar telefone, Android, veículo, rádio e adaptador;
2. aprovar o recorte do MVP;
3. consolidar contratos e máquina de estados;
4. criar variantes `demo` e `real`;
5. implementar seleção, conexão e handshake ELM327;
6. validar repetidamente com o veículo parado;
7. documentar capacidades reais antes de implementar gauges e fórmulas.

Especialista inicial recomendado: Kotlin/Android. Primeiro pacote de trabalho: contratos de sessão e telemetria, seguido pelo gateway Bluetooth/ELM327; a UI deve continuar consumindo fixtures até o transporte passar pelo checkpoint de bancada.
