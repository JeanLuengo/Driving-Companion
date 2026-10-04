# DECISIONS — decisões definitivas

Status: fonte da verdade para as próximas execuções.  
Revisão: 2026-09-29.  
Fonte histórica: [conversa compartilhada — Ativar funções no Up TSI](https://chatgpt.com/share/6a9b1400-7a28-83e9-88be-67fb7c323b34).

As referências **U01–U47** identificam, em ordem cronológica, as 47 mensagens do usuário na conversa compartilhada. **Axx** identifica a resposta correspondente. Foram conferidas as 94 mensagens e expandidos os textos recolhidos. A instrução atual do proprietário estabelece a autoridade deste arquivo.

## 1. Autoridade e execução

### DEC-001 — Fonte da verdade

Este arquivo governa a documentação e a implementação subsequentes. Outros documentos e o código devem respeitar as decisões aqui registradas. Divergências em material produzido anteriormente não substituem estas decisões.

Somente escolhas definitivas pertencem ao registro. Sugestões, hipóteses e exemplos não devem ser promovidos a requisitos por execuções posteriores. A ausência de uma decisão não autoriza inventá-la como se já tivesse sido aprovada.

Origem: instrução atual do proprietário.

### DEC-002 — Documentação antes da implementação

A etapa preparatória produz documentação completa e detalhada para orientar o Codex. A implementação posterior deve partir da documentação e do objetivo solicitado, não de uma reconstrução livre do brainstorming.

Esta missão está limitada à consolidação das decisões, sem implementar funcionalidades.

Origem: U40–U45 e instrução atual.

## 2. Produto e dispositivo

### DEC-003 — Complementar o painel

O aplicativo reúne música, telemetria útil e interpretação dos dados do veículo. Deve complementar o painel original, sem disputar sua função ou exigir que o motorista procure no celular informações que já lê melhor diante do volante.

Origem: U24–U27, U34 e U39.

### DEC-004 — Um único telefone

O modo de direção roda no celular principal. Música, navegação e aplicativo ficam no mesmo telefone; o rádio do carro continua sendo a saída de áudio por Bluetooth.

Origem: U30, confirmado pela continuidade em U31.

### DEC-005 — Telemetria OBD-II por Bluetooth

A interface personalizada deve consumir dados do veículo por meio do adaptador OBD-II Bluetooth do usuário.

Origem: U08–U09 e U30–U31.

### DEC-006 — Ativação pelo Bluetooth do rádio

A experiência desejada começa com a conexão Bluetooth ao rádio VW: conectar ao OBD-II, abrir o aplicativo de direção e disponibilizar Spotify e Google Maps/Waze no celular principal.

Esta decisão define o comportamento desejado; não declara que permissões e restrições do Android já foram validadas.

Origem: U30–U31.

## 3. Home e áreas do aplicativo

### DEC-007 — Música protagonista

O espectro de áudio deve ser enorme e ocupar o destaque principal da Home. Os três instrumentos do carro ficam abaixo, em posição secundária. A Home não é uma tela de diagnóstico.

Origem: U13, U17 e U24–U26; reafirmação final em U39–U40.

### DEC-008 — Hierarquia da Home

A ordem dos elementos, de cima para baixo, é:

1. Energy Bar.
2. Espectro de áudio.
3. Informações e controles de música.
4. Três manômetros.
5. Menu rápido entre abas.

Origem: layout fornecido em U25 e confirmado em U26.

### DEC-009 — Sem velocímetro ou conta-giros na Home

A Home não deve mostrar velocidade nem acrescentar um painel técnico de RPM e outras métricas no lugar da experiência musical. Informações detalhadas pertencem às áreas específicas.

Origem: A25 aceita em U26; U27; correção final em U39, aprovada em U40.

### DEC-010 — Mídia legível e utilizável

Devem estar presentes o nome da música, o artista e controles grandes para pausar, voltar e pular a faixa.

Origem: U24–U26.

### DEC-011 — Três manômetros com ponteiro

Os instrumentos da Home representam pressão do turbo, temperatura do óleo e tensão da bateria. Simulam manômetros analógicos, com ponteiro e número menor no centro: leitura imediata pelo ponteiro e conferência pelo número.

Origem: U17 e U24; confirmação dos três instrumentos em U39–U40.

### DEC-012 — Áreas separadas por finalidade

O aplicativo deve oferecer áreas para Home/música, desempenho, economia, navegação, configurações e saúde/diagnóstico. Telemetria detalhada e investigação de saúde não devem ocupar a Home permanentemente.

Origem: U14, U17, U25, U34 e U38–U40.

### DEC-013 — Feedback de economia

A condução deve ter feedback visual de eficiência, perceptível na Home e mais pronunciado na área de economia.

Origem: U18, desenvolvido em U20–U23.

## 4. Linguagem visual

### DEC-014 — Minimalismo e leitura em um relance

A interface deve usar traços minimalistas, hierarquia clara e instrumentos interpretáveis com uma olhada. O interesse visual da música não deve comprometer a utilidade dos controles nem a legibilidade da telemetria.

Origem: U24–U27.

### DEC-015 — Espectro musical verdadeiro

As barras são verticais e mantêm a ordem de frequências: graves à esquerda, médios no meio e agudos à direita. Sua altura e movimento representam a música. Dados do carro, inclusive boost, não alteram sua amplitude.

Origem: U22–U23.

### DEC-016 — Canais visuais independentes

Áudio e condução devem permanecer simultaneamente legíveis: o áudio determina a altura das barras; a energia/intenção de condução determina a cor. A energia não deve deformar o espectro para representar o carro.

Origem: U23 e aceitação em U24.

### DEC-017 — Gradientes conforme a condução

A atmosfera visual acompanha a exigência da condução por transições graduais: azul em repouso/baixa exigência, verde na condução suave, amarelo com maior exigência e vermelho na exigência elevada. As mudanças são gradientes, não trocas abruptas de tema.

Origem: U20–U23.

### DEC-018 — Energy Bar separada

Existe uma barra superior inspirada nas shifting lights de competição, representando a energia da condução. Ela permanece separada do espectro musical e participa da linguagem de cores do aplicativo.

Origem: U19–U21; posição e permanência confirmadas em U25–U26.

### DEC-019 — Evitar distrações pessoais

A experiência de direção não deve ser ocupada por mensagens e elementos que desviem a atenção. Isso não elimina os avisos de saúde e as notificações do próprio acompanhamento do veículo, solicitados posteriormente.

Origem: U27, complementado por U35.

## 5. Plataforma e responsabilidades

### DEC-020 — Android nativo

A base tecnológica é Android nativo, com Kotlin e Jetpack Compose.

Essa decisão permanece válida para o aplicativo Android. A ampliação posterior para iOS está registrada em DEC-033.

Origem: proposta de A31, cuja correção solicitada em U32 se limita à composição da Energy Engine; base mantida na consolidação técnica e documental subsequente.

### DEC-021 — Driver Intent separado de Health

Driver Intent representa quanto o motorista está exigindo do carro no momento. Health representa a condição do veículo. Temperatura do óleo e do líquido de arrefecimento não entram no cálculo de Driver Intent.

Aquecimento excessivo é assunto de atenção/saúde, não um sinal de maior intenção de desempenho.

Origem: correção explícita de U32 e reafirmação em U34–U35.

### DEC-022 — Diagnóstico que traduz dados

A área de saúde/diagnóstico deve apresentar score de saúde, pontos de atenção e explicações compreensíveis baseadas nas métricas adquiridas. Deve permitir entender os dados disponíveis, não apenas listar perigos ou valores sem significado.

Origem: U34, confirmado em U35.

### DEC-023 — Driver Coach e alertas

O aplicativo deve identificar hábitos de condução que merecem atenção e apresentar orientações no aplicativo ou por notificação. Situações sérias detectadas devem gerar notificação no celular.

Orientações e alertas derivam das métricas adquiridas; exemplos da conversa não confirmam a disponibilidade de um sensor específico no veículo.

Origem: U34–U35.

## 6. Aquisição, processamento e histórico

### DEC-024 — Monitoramento adaptativo

A aquisição não deve consultar todos os dados na mesma frequência nem executar diagnósticos completos o tempo inteiro. Deve manter acompanhamento recorrente das métricas essenciais e consultar dados específicos em intervalos maiores ou quando uma condição relevante justificar a consulta.

Eventos como aumento de carga do motor devem poder alterar a prioridade de investigação. O processamento deve reagir aos dados e às necessidades do momento.

Origem: U35.

### DEC-025 — Investigação completa sob demanda

Abrir a tela de diagnóstico deve solicitar a visão mais completa dos dados disponíveis. Essa investigação não deve ser executada permanentemente apenas para manter uma tela não consultada.

Origem: U35.

### DEC-026 — Eficiência de recursos

Evitar processamento, consumo de bateria e ocupação de armazenamento sem benefício para o usuário. Verificações periódicas e investigação acionada por contexto devem reduzir trabalho desnecessário.

Origem: U35 e U37.

### DEC-027 — Histórico dos últimos 10 dias

Manter logs dos últimos **10 dias** para consulta posterior.

Origem: solicitação explícita de U35.

### DEC-028 — Ocorrências excepcionais persistentes

Casos excepcionais devem ser salvos de forma persistente, além da janela do histórico regular. O registro deve permitir revisar o ocorrido e compartilhar seu contexto com um mecânico ou uma IA para análise posterior. A ocorrência relevante também deve ser notificada.

Origem: U35.

## 7. Documentação aprovada

### DEC-029 — Markdown profissional

Produzir documentação modular, completa e detalhada, em Markdown profissional, abrangendo objetivo do produto, linguagens, metodologia, arquitetura, engines, dados, interface e engenharia, organizada para orientar as próximas tarefas do Codex.

Origem: U40–U45.

### DEC-030 — Doze fases documentais

A sequência documental aceita é:

| Fase | Tema |
| --- | --- |
| 1 | Product DNA |
| 2 | Arquitetura |
| 3 | Android |
| 4 | OBD |
| 5 | Engines |
| 6 | Persistência |
| 7 | Design System |
| 8 | Especificações das telas |
| 9 | Performance |
| 10 | AI |
| 11 | Developer Guide |
| 12 | ADR — registros de decisões arquiteturais |

Cada fase reúne documentos e termina com revisão antes de avançar. Um tema documental não transforma automaticamente todas as funcionalidades ou escolhas técnicas discutidas naquele tema em decisões de implementação.

Origem: plano de A44, aceito em U45; pedido de todas as fases em U42 e de progressão em U44.

### DEC-031 — Conteúdo da Fase 1

A Fase 1 contém os oito documentos fundamentais:

- `00_ProjectConstitution.md`
- `01_ProductVision.md`
- `02_ProductGoals.md`
- `03_Glossary.md`
- `04_FunctionalRequirements.md`
- `05_NonFunctionalRequirements.md`
- `06_ProductPhilosophy.md`
- `07_UserExperiencePrinciples.md`

Origem: A44–A45 e pedido de entrega em U45.

### DEC-032 — Conteúdo da Fase 2

A Fase 2 trata da arquitetura e contém:

- `Architecture.md`
- `SystemOverview.md`
- `DataFlow.md`
- `ModuleCommunication.md`
- `Providers.md`
- `Repository.md`
- `DependencyGraph.md`
- `EventBus.md`
- `StateMachine.md`

Origem: sequência de A44 aceita em U45, precedida pelo pedido de progressão em U44.

## 8. Ampliações do proprietário em 2026-09-29

### DEC-033 — Android recente e iOS

O produto deve funcionar em versões recentes de Android e também em iOS. O POCO X7 Pro com Android 16 e HyperOS 3.3.302.0 é o primeiro aparelho de referência informado para Android. Ainda não há iPhone de referência.

Esta ampliação não anula a implementação Android nativa de DEC-020; a tecnologia iOS e a faixa mínima de versões devem ser definidas e verificadas separadamente. Compatibilidade com todos os aparelhos e adaptadores não pode ser inferida do teste em um telefone.

Origem: instrução explícita do proprietário nesta tarefa.

### DEC-034 — Música e espectro digital reais no MVP

Música e espectro real fazem parte do primeiro MVP. O espectro deve representar o áudio digital da faixa em reprodução no dispositivo; captação pelo microfone e animação simulada não satisfazem esse requisito. Spotify foi indicado como obrigatório para o produto.

A viabilidade de obter amostras digitais de um player externo depende das APIs e da política do player em cada plataforma. Esta decisão expressa o objetivo do produto, não comprova acesso ao sinal digital do Spotify.

Origem: esclarecimentos explícitos do proprietário nesta tarefa.

## 9. Fidelidade ao mockup em 2026-10-01

### DEC-035 — Navegação principal como no mockup interativo

A implementação nativa deve preservar os cinco destinos principais da referência atual: **Home, Música, Navegação, Performance e Mais**. Home e Música são destinos distintos; Configurações, Saúde/Diagnóstico e Economia permanecem acessíveis pelo hub Mais. Isso especifica a navegação de DEC-012, sem remover suas áreas funcionais.

O painel Performance mantém cinco instrumentos (Contexto, Velocidade, Motor, Temperaturas e Combustível), com o motor em destaque e adaptação de layout à orientação. Medições ausentes, não suportadas ou antigas não recebem números fictícios nem ponteiros; limites visuais provisórios não são limites mecânicos aprovados.

Complemento explícito do proprietário em 2026-10-01: os cinco mostradores devem aparecer simultaneamente na tela do celular, **sem scroll lateral**. A geometria deve limitar o diâmetro à altura disponível, e os números/unidades devem acompanhar o tamanho real de cada mostrador. Esta exigência substitui a rolagem horizontal da referência web em telas estreitas.

As duas referências fotográficas enviadas depois especificam **layouts alternáveis e compactos**. O modelo **Central** organiza RPM dominante entre dois blocos laterais, cada um com dois instrumentos; **5 círculos** organiza temperaturas, velocidade, RPM, contexto e combustível, com o maior círculo no centro. Em retrato, Central adapta-se a RPM acima de dois blocos, e 5 círculos à grade 2–1–2. Os intervalos entre os elementos são de até 4 dp, sem distribuir artificialmente os mostradores pela largura inteira. O seletor deve preservar a escolha localmente. As fotos orientam a organização; não autorizam inventar marcha, pressão dos pneus, limites mecânicos ou indicadores sem dados reais.

Origem: meta editada pelo proprietário, referência atual em `web-preview/` e pedidos explícitos de 2026-10-01 com duas fotos de clusters.
