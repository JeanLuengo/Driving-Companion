> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../DECISIONS.md) e [plano vigente](../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

# Orçamento de performance

Performance é requisito de aceitação, não fase final de otimização.

| Módulo | Política |
| --- | --- |
| OBD Scheduler | Só consulta PIDs necessários; adapta frequência ao contexto |
| Driver Intent | Recalcula apenas quando entrada relevante muda |
| Health | Avalia em eventos, janelas lentas e fim de viagem; não em cada frame |
| Theme | Reage a estados, sem loop permanente |
| Compose | Recompõe widgets afetados; não tela inteira |
| Visualizador | Única rotina contínua, limitada por visibilidade e reprodução |
| Persistência | Escreve snapshots/resumos, não cada amostra |

Metas iniciais precisam ser medidas em dispositivo de referência antes de serem tratadas como compromisso de release: uso de CPU em cruzeiro, RAM, bateria/hora, tempo de conexão OBD e latência visual.
