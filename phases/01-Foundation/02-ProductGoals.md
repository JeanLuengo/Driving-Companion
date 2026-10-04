> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Product Goals
phase: 01-foundation
status: approved
version: 0.1
---

# Objetivos de produto

## Objetivos

- Exibir música de modo dominante e semanticamente correto.
- Conectar telemetria OBD sem reduzir estabilidade, bateria ou clareza visual.
- Diferenciar “motorista está exigindo o carro” de “carro requer atenção”.
- Transformar eventos em explicações baseadas em contexto e evidência.
- Entrar e sair do modo de direção de forma simples, reversível e degradável.

## Metas mensuráveis iniciais

| Área | Meta para validar em hardware de referência |
| --- | --- |
| Home | estado perceptível em menos de 500 ms |
| Conexão OBD | reportar sucesso/falha e qualidade em até 5 s após tentativa |
| UI | apenas visualizador musical com atualização contínua enquanto há reprodução |
| Sessão | encerrar conexões e trabalhos ao sair do modo de direção |
| Dados | persistir eventos e resumos, não todas as amostras |

Valores de CPU, RAM, bateria e FPS viram metas de release somente após instrumentação no dispositivo-alvo. Não há objetivo válido que conflite com a Constituição.
