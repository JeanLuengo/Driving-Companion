# Decisões e validações pendentes

Atualizado: 2026-09-08. Fonte: [DECISIONS.md](DECISIONS.md).

Todos os itens abaixo estão abertos. São lacunas de especificação ou validação, não autorização para escolher silenciosamente uma solução. Responsável por novas escolhas de produto: proprietário; responsável pela preparação das propostas: execução documental da fase indicada.

| ID | Questão a resolver | Já decidido / limite | Fase | Evidência ou decisão necessária |
| --- | --- | --- | --- | --- |
| OPEN-001 | Fronteiras e comunicação de módulos. | Separação Intent/Health; Kotlin/Compose. | 2 | Contratos, dependências e proposta de mecanismo de estado/eventos. |
| OPEN-002 | Estados de sessão e falhas parciais. | Um telefone; experiência acionada pelo rádio. | 2–3 | Transições, cancelamento, reconexão e comportamento após perda de capacidades. |
| OPEN-003 | Dispositivo e versões Android de referência. | Celular principal; não Note 8 obrigatório. | 3 | Modelo/versão do telefone do usuário e matriz de teste. |
| OPEN-004 | Ativação automática e permissões. | Fluxo desejado de DEC-006. | 3 | Pesquisa primária atual e ensaio de permissões/lifecycle no dispositivo. |
| OPEN-005 | Mídia e acesso ao espectro. | Nome/artista/controles e espectro real. | 3, 5 | API e compatibilidade com player; política se áudio ou controle indisponível. |
| OPEN-006 | Adaptador e sinais disponíveis. | OBD-II Bluetooth; três instrumentos desejados. | 4 | Identificação do adaptador, leituras reais e matriz de métricas suportadas. |
| OPEN-007 | Prioridades e frequências de aquisição. | Scheduler adaptativo; completo sob demanda. | 4 | Capacidade medida, conjunto de consultas, timeout e critérios de promoção/redução. |
| OPEN-008 | Qualidade, ausência e idade de dados. | Não há política aprovada de fallback. | 2, 4, 8 | Estados e apresentação; não presumir ocultação nem valor substituto. |
| OPEN-009 | Driver Intent e Energy Bar. | Óleo/coolant excluídos; intenção controla cor, não amplitude. | 5, 7 | Entradas, fórmula, escala, suavização, preenchimento e eventual piscar. |
| OPEN-010 | Eficiência e relação com intenção. | Feedback mais pronunciado em economia. | 5, 8 | Score/medida e relação visual sem confundir estado momentâneo e histórico. |
| OPEN-011 | Health Score e Coach. | Explicações, score, hábitos e alertas. | 5 | Critérios, evidência, limiares, incerteza e validação por veículo. |
| OPEN-012 | Entrega de notificações. | Situações sérias notificadas; evitar distrações pessoais. | 3, 5, 8 | Gravidade, repetição, controles, permissões e texto dos avisos. |
| OPEN-013 | Corte e resolução dos logs. | Janela regular de 10 dias está decidida. | 6 | Dias corridos ou calendário, amostragem/agregação, timezone e limpeza. |
| OPEN-014 | Persistência de casos excepcionais. | Sobrevivem à janela regular e podem ser compartilhados. | 6 | Classificação, conteúdo, retenção além da janela, limite e exclusão pelo usuário. |
| OPEN-015 | Banco, buffer e exportação. | Tecnologia, duração de buffer e formato não decididos. | 6 | Comparação de opções e proposta de esquema/formatos. |
| OPEN-016 | Navegação. | Área própria e Google Maps/Waze na experiência desejada. | 3, 5, 8 | Abertura externa ou outra integração; capacidades e limites comprovados. |
| OPEN-017 | Tokens visuais, acessibilidade e estados. | Hierarquia, canais e progressão de cor definidos. | 7–8 | Dimensões, contraste, textos, estados vazios e interação. |
| OPEN-018 | Orçamento de recursos. | Eficiência é requisito, sem números aprovados. | 9 | Metodologia, aparelho, workload, medições e proposta de orçamento. |
| OPEN-019 | IA e tratamento de dados. | Compartilhar contexto para IA/mecânico está no escopo. | 6, 10 | Formato, privacidade e controle de envio; eventual IA integrada exige decisão distinta. |
| OPEN-020 | Testes, CI, distribuição e evolução. | Documentar antes de implementar. | 11–12 | Ferramentas, licença, repositório, política de branches/releases e ADRs efetivos. |
| OPEN-021 | Recorte de implementação. | As 12 fases são de documentação. | 11 | MVP, ordem de módulos e pendências bloqueantes de cada módulo. |

## Não reabrir como se estivesse indefinido

A janela regular de 10 dias, o telefone principal, a base Kotlin/Compose, a ordem da Home e a exclusão de óleo/coolant de Driver Intent já estão decididos. Os itens abertos refinam execução e verificação; não anulam essas escolhas.

## Fechamento

Para fechar um item, registrar decisão do proprietário quando necessária, evidência técnica, documentos afetados e data. Pesquisa ou teste pode resolver uma dúvida factual; não aprova sozinho uma escolha de produto.

## Material anterior

Pendências anteriores foram reorganizadas aqui. A antiga linha genérica de retenção não deve ser interpretada como liberdade para substituir os 10 dias por outra janela.
