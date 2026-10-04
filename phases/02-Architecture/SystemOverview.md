---
phase: 2
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Visão geral do sistema

## Contexto de execução

O Driving Companion executa no telefone principal. O rádio VW fornece a conexão Bluetooth que inicia a experiência desejada e permanece como saída de áudio; OBD-II Bluetooth fornece telemetria. Mídia e navegação são usadas pelo mesmo telefone.

A conectividade com cada elemento é independente. O produto não deve assumir que rádio conectado implica OBD conectado, que mídia está disponível, ou que todos os instrumentos possuem sinal.

## Capacidades

| Capacidade | Finalidade | Estado mínimo exposto | Decisão relacionada |
| --- | --- | --- | --- |
| Rádio | gatilho da experiência e áudio | indisponível, disponível, perdido | DEC-004, DEC-006 |
| OBD | telemetria | desconectado, conectando, disponível, degradado | DEC-005 |
| Mídia | título, artista, ações e espectro quando possível | indisponível, sem reprodução, ativo, limitado | DEC-007, DEC-010, DEC-015 |
| Navegação | área e acesso a provedor | disponível, indisponível, externo | DEC-012 |
| Diagnóstico | investigação e explicação | ocioso, solicitando, disponível, limitado | DEC-022, DEC-025 |
| Histórico | consulta regular e ocorrências | disponível, vazio, limitado, erro | DEC-027, DEC-028 |

Os nomes dos estados são arquitetura de referência; as transições e o modelo final serão definidos em [StateMachine](StateMachine.md).

## Caminhos de produto

### Caminho de condução normal

1. O rádio fica disponível.
2. A sessão tenta disponibilizar as capacidades previstas.
3. A Home continua útil com os estados realmente disponíveis.
4. O usuário vê música como conteúdo dominante; telemetria complementar ocupa os manômetros.
5. O agendador evita investigação completa sem demanda.

### Caminho de investigação

1. Usuário abre saúde/diagnóstico.
2. A intenção de investigação é encaminhada para aquisição.
3. O sistema apresenta dados, qualidade e explicações possíveis.
4. Limitações de sinal ficam visíveis em vez de preenchidas por aproximação.

### Caminho de ocorrência

1. Estado/regra identifica um caso relevante segundo política futura.
2. Uma ocorrência recebe contexto.
3. O caso é preservado além do histórico regular e pode ser consultado/compartilhado.
4. Casos sérios acionam a política de notificação ainda a especificar.

## Degradação

- Sem OBD: música e navegação não devem deixar de funcionar por esse motivo.
- Sem mídia: Home mantém a estrutura, mas não simula espectro.
- Sem métrica para um instrumento: o estado de ausência deve ser honesto; o tratamento visual é pendência de tela.
- Com diagnóstico incompleto: explicações devem expressar a limitação, não diagnóstico definitivo.
- Sem capacidade de auto-início: não falsificar a experiência; a Fase 3 validará alternativas.

## Fora deste documento

Não determina serviços de Android, permissões, SDK, mecanismos de controle de players, conexão automática, PIDs, intervalos, cache, fórmulas ou notificação.

## Referências

[Arquitetura](Architecture.md) · [Máquina de estados](StateMachine.md) · [Fase 3](../03-Android/README.md)
