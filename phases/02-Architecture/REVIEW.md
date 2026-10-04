# Revisão da Fase 2 — Arquitetura

Data: 2026-09-08. Resultado: nove documentos redigidos e revisão de consistência concluída. A fase produz arquitetura de referência; não implementa código, testa hardware ou escolhe detalhes técnicos pendentes.

## Entregas

| Documento | Pergunta respondida |
| --- | --- |
| [Architecture](Architecture.md) | Quais fronteiras lógicas preservam as decisões de produto? |
| [SystemOverview](SystemOverview.md) | Quais capacidades existem e como degradam? |
| [DataFlow](DataFlow.md) | Como leituras, estados e intenções trafegam? |
| [ModuleCommunication](ModuleCommunication.md) | Que mensagens podem cruzar cada fronteira? |
| [Providers](Providers.md) | Quem expõe cada estado de domínio? |
| [Repository](Repository.md) | Como fontes são isoladas de consumidores? |
| [DependencyGraph](DependencyGraph.md) | Que direções de dependência são permitidas? |
| [EventBus](EventBus.md) | Que eventos existem sem escolher um EventBus concreto? |
| [StateMachine](StateMachine.md) | Como sessão e capacidades evoluem? |

## Cobertura das decisões

| Decisões | Cobertura |
| --- | --- |
| DEC-003–006 | telefone principal, rádio/OBD, início desejado e capacidades independentes |
| DEC-007–019 | Home musical, semântica do espectro, Theme e limite de distração preservados nas fronteiras |
| DEC-020 | arquitetura compatível com Kotlin/Compose; sem fixar bibliotecas auxiliares |
| DEC-021–023 | Intent/Health separados; diagnóstico, Coach e alertas no fluxo correto |
| DEC-024–026 | Scheduler orientado a demanda e investigação sob demanda |
| DEC-027–028 | histórico regular de 10 dias e ocorrências persistentes preservados |
| DEC-029–032 | documentação modular e nove artefatos da Fase 2 |

## Pendências mantidas

- OPEN-001: mecanismo concreto de estado/eventos.
- OPEN-002: capacidade mínima da sessão, transições detalhadas e recuperação.
- OPEN-008: taxonomia de qualidade, ausência e idade dos dados.
- OPEN-003–007, OPEN-009–021: seguem para fases especializadas.

Nenhuma foi resolvida por inferência. Em especial, não foi adotado `StateFlow`, `SharedFlow`, EventBus externo, Room, SQLite direto, duração de buffer, matriz de PIDs, frequência de consultas ou fórmula de intenção.

## Verificação documental

- Os nove nomes exigidos por DEC-032 existem.
- Todos os documentos apontam para DECISIONS e/ou pendências aplicáveis.
- Os diagramas preservam a regra UI → intenções e estados; não há dependência direta UI → OBD.
- A referência a 10 dias aparece como requisito vigente, sem substituição por retenção somente por evento.
- Leitura OBD, mídia e histórico podem estar limitados sem fabricar dados.

## Limite do resultado

A arquitetura é suficiente para orientar a redação das Fases 3–6, mas não para implementar módulos que dependem das pendências acima. O próximo trabalho é a Fase 3 — Android, que deverá reunir evidência atualizada de plataforma e validar o fluxo desejado no dispositivo-alvo.
