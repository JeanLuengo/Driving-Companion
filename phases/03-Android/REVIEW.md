# Revisão da Fase 3 — Android

Data: 2026-09-08. Resultado: oito documentos redigidos e revisão de consistência concluída. A revisão organiza limites e evidência atual da plataforma Android; não valida aparelho, rádio, adaptador OBD, player, integração de navegação ou implementação.

## Entregas

| Documento | Pergunta respondida |
| --- | --- |
| [AndroidArchitecture](AndroidArchitecture.md) | Como separar UI, domínio e adaptadores Android? |
| [ForegroundService](ForegroundService.md) | Em que condições um serviço visível pode ser candidato? |
| [Bluetooth](Bluetooth.md) | Como tratar rádio e OBD como capacidades distintas? |
| [MediaSession](MediaSession.md) | O que se pode apresentar/controlar sem prometer acesso externo? |
| [Permissions](Permissions.md) | Quando e por que cada consentimento candidato é solicitado? |
| [Lifecycle](Lifecycle.md) | Como sessão e capacidades degradam e retomam? |
| [PowerManagement](PowerManagement.md) | Como transformar eficiência em critérios mensuráveis? |
| [BackgroundTasks](BackgroundTasks.md) | O que precisa ser testado para a ativação desejada? |

## Cobertura das decisões

| Decisões | Cobertura |
| --- | --- |
| DEC-004–006 | telefone principal, rádio/OBD separados e ativação como comportamento desejado, não garantido |
| DEC-007–010 | Home musical, metadados e controles tratados como capacidade real, com fallback explícito |
| DEC-015–018 | espectro musical preserva origem de áudio; intenção apenas afeta aparência |
| DEC-019 e DEC-023 | notificações são condicionais, com consentimento e política de distração ainda a fechar |
| DEC-020 | fronteiras compatíveis com Kotlin/Compose, sem bibliotecas auxiliares impostas |
| DEC-024–026 | trabalho adaptativo, diagnóstico sob demanda e recursos proporcionais à sessão |
| DEC-029–030 | fase modular e revisão antes do avanço |

## Evidência externa conferida

As regras documentadas foram confrontadas com documentação primária atual do Android: permissões Bluetooth em Android 12+, permissão de notificação em Android 13+, tipos e restrições de FGS, broadcasts, início de Activity em segundo plano, Companion Device Manager e `Visualizer`. Os links oficiais estão junto das afirmações nos documentos correspondentes. Eles descrevem regras gerais da plataforma; não são evidência de compatibilidade com o telefone do usuário.

## Pendências preservadas

- OPEN-002: requisitos mínimos, recuperação e política de sessão.
- OPEN-003: telefone/versão Android de referência.
- OPEN-004: ativação por rádio, permissões, receiver/FGS e ensaio real.
- OPEN-005: metadados, comandos e espectro no player/rota de áudio escolhidos.
- OPEN-006–007: adaptador, protocolo, PIDs, cadência, timeout e reconexão.
- OPEN-008: qualidade/idade e apresentação de dados limitados.
- OPEN-012: gravidade, repetição e controles de alertas.
- OPEN-016: integração de navegação.
- OPEN-018: orçamento medido de recursos.

Nenhuma dessas lacunas foi resolvida por inferência. Em especial, não foram aprovados FGS, Companion Device Manager, versão Android mínima, `MediaSessionService`, `Visualizer`, WorkManager, permissões de localização, automação de abertura de tela ou uma política de reconexão.

## Verificação documental

- Os oito nomes previstos para a Fase 3 existem e estão indexados no README.
- Todos distinguem decisão de produto, evidência de plataforma e validação ainda exigida.
- Rádio, OBD e mídia permanecem capacidades independentes.
- O texto não permite UI → OBD direta, nem inclui óleo/coolant em Driver Intent, nem altera a semântica musical do espectro.
- DEC-006 foi transformada em matriz de teste, não em alegação de funcionamento automático.

## Limite do resultado e próximo trabalho

A Fase 3 fornece condições para planejar os testes Android e documentar OBD na Fase 4. Ainda não é seguro iniciar módulos dependentes de rádio, OBD ou mídia sem resolver as pendências que os bloqueiam. A Fase 4 deve levantar a matriz de sinais e a capacidade real do adaptador, sem prometer PID, taxa de consulta ou protocolo antes da evidência.
