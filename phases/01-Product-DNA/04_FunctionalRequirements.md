---
phase: 1
version: 0.2
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Requisitos funcionais

## Escopo e leitura

Cada requisito deriva de uma decisão existente. Os critérios são cenários para futura verificação, não resultados já obtidos. Políticas necessárias mas não decididas constam de [TODO_ARCHITECTURE.md](../../TODO_ARCHITECTURE.md).

| ID | Requisito | Critério de aceitação | Origem |
| --- | --- | --- | --- |
| FR-001 | Executar no celular principal com áudio no rádio Bluetooth. | Fluxo documentado não exige um segundo telefone. | DEC-004 |
| FR-002 | Consumir telemetria OBD-II por Bluetooth. | Apresentar leitura real de uma métrica suportada com evidência do adaptador usado. | DEC-005 |
| FR-003 | Iniciar a experiência pela conexão ao rádio VW. | Demonstrar a sequência de conexão OBD, aplicativo e disponibilidade de mídia/navegação no dispositivo-alvo. | DEC-006 |
| FR-004 | Apresentar os cinco grupos da Home na ordem definida. | Energy Bar → espectro → mídia → manômetros → menu. | DEC-008 |
| FR-005 | Exibir música e artista, com controles grandes de pausar, voltar e pular. | Os controles correspondem às ações especificadas sobre a reprodução. | DEC-010 |
| FR-006 | Apresentar instrumentos de boost, óleo e bateria com ponteiro e número secundário. | Revisão visual confirma os três instrumentos; validação de sinais é registrada separadamente. | DEC-011 |
| FR-007 | Oferecer áreas de desempenho, economia, navegação, configurações e saúde. | Menu dá acesso às finalidades sem exigir diagnóstico permanente na Home. | DEC-012 |
| FR-008 | Oferecer feedback visual de eficiência, mais pronunciado em economia. | Comparação das duas áreas evidencia o foco de economia. | DEC-013 |
| FR-009 | Renderizar espectro musical ordenado e vertical. | Estímulos graves, médios e agudos afetam posições correspondentes. | DEC-015 |
| FR-010 | Aplicar intenção à cor sem alterar amplitude musical. | Variação de intenção com áudio constante preserva as alturas. | DEC-016 |
| FR-011 | Usar transições em gradiente de azul a verde, amarelo e vermelho conforme exigência. | Cenário progressivo não troca abruptamente o tema. | DEC-017 |
| FR-012 | Manter Energy Bar superior e separada do espectro. | Layout e estados preservam a separação. | DEC-018 |
| FR-013 | Processar Driver Intent separadamente de Health. | Mudanças isoladas de óleo/coolant não afetam intenção. | DEC-021 |
| FR-014 | Apresentar score, pontos de atenção e explicações das métricas. | Tela de diagnóstico documenta dado, significado e informação de saúde. | DEC-022 |
| FR-015 | Apresentar orientações de hábitos e notificar situações sérias detectadas. | Cenários de orientação e ocorrência séria possuem saídas distintas documentadas. | DEC-023 |
| FR-016 | Ajustar consultas por necessidade e contexto. | Consulta específica não usa obrigatoriamente o mesmo ritmo das métricas essenciais. | DEC-024 |
| FR-017 | Solicitar investigação mais completa ao abrir diagnóstico. | A abertura altera a demanda de aquisição conforme especificação futura. | DEC-025 |
| FR-018 | Manter logs regulares dos últimos 10 dias. | Teste de corte temporal preserva a janela definida. | DEC-027 |
| FR-019 | Preservar ocorrências excepcionais além da janela regular. | Expiração do histórico não remove o caso excepcional. | DEC-028 |
| FR-020 | Permitir consulta e compartilhamento do contexto de ocorrências. | Registro exportável ou compartilhável permite revisar o ocorrido. | DEC-028 |

## Cenários que exigem especificação antes do código

- **FR-002/006:** sensor não suportado, timeout, desconexão e leitura inválida. A decisão do instrumento não autoriza inventar valor.
- **FR-003:** permissão recusada e execução em segundo plano. Não presumir que o fluxo automático está garantido.
- **FR-005/009:** player sem acesso ao áudio e mídia pausada. Não selecionar um fallback sem decisão.
- **FR-008/010/012/014:** fórmulas, escalas, calibração e apresentação de incerteza ainda não fixadas.
- **FR-015:** classificação de gravidade, repetição de aviso e entrega de notificação dependem de especificação.
- **FR-018/019:** corte de 10 dias, qualidade dos logs, reinício do telefone, limite de armazenamento e exclusão manual precisam de política.

## Limite da entrega

A existência de FR-001–020 não define todos como MVP. Prioridade de desenvolvimento, lotes de release e dependências de implementação serão especificados posteriormente sem reduzir silenciosamente o escopo aprovado.
