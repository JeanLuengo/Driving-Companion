# Plano das 12 fases de documentação

Atualizado: 2026-09-08. Fonte normativa: [DECISIONS.md](DECISIONS.md).

## Estado real

As Fases 1–12 foram redigidas e revisadas contra as decisões consolidadas. Este plano não configura execução em segundo plano nem um agendamento.

Os arquivos anteriores em `docs/`, `specs/`, `adr/`, `phases/01-Foundation/` e `phases/02-Domain-Architecture/` são material legado não revalidado. Seus antigos rótulos de aprovação não demonstram conformidade com a fonte atual.

## Sequência e revisão

| Fase | Tema | Estado | Critério de saída |
| --- | --- | --- | --- |
| 1 | [Product DNA](phases/01-Product-DNA/README.md) | Oito documentos redigidos; revisão documental concluída. Pendências explícitas. | Cobertura das 32 decisões, rastreabilidade e ausência de escolhas silenciosas. |
| 2 | [Arquitetura](phases/02-Architecture/README.md) | Nove documentos redigidos; revisão documental concluída. Pendências explícitas. | Definir fronteiras, contratos e estados; distinguir propostas técnicas de decisões aprovadas. |
| 3 | [Android](phases/03-Android/README.md) | Oito documentos redigidos; revisão documental concluída. | Evidência de plataforma, limites e matriz de teste documentados; hardware ainda não validado. |
| 4 | [OBD](phases/04-OBD/README.md) | Sete documentos redigidos; revisão documental concluída. | Contratos e protocolo de validação documentados; matriz real exige ensaio de hardware. |
| 5 | [Engines](phases/05-Engines/README.md) | Sete documentos redigidos; revisão documental concluída. | Contratos e testes documentados; fórmulas, limiares e entradas seguem pendentes. |
| 6 | [Persistência](phases/06-Persistence/README.md) | Sete documentos redigidos; revisão documental concluída. | Contratos preservam 10 dias/ocorrências; corte, banco e política de dados seguem abertos. |
| 7 | [Design System](phases/07-Design-System/README.md) | Seis documentos redigidos; revisão documental concluída. | Tokens e limites visuais documentados; valores medidos seguem pendentes. |
| 8 | [Especificações das telas](phases/08-Screen-Specifications/README.md) | Sete documentos redigidos; revisão documental concluída. | Estados, ações, indisponibilidades e navegação documentados. |
| 9 | [Performance](phases/09-Performance/README.md) | Cinco documentos redigidos; revisão documental concluída. | Método/gates definidos; números aguardam aparelho e medições. |
| 10 | [AI](phases/10-AI/README.md) | Quatro documentos redigidos; revisão documental concluída. | Compartilhamento decidido separado de qualquer IA integrada. |
| 11 | [Developer Guide](phases/11-Developer-Guide/README.md) | Cinco documentos redigidos; revisão documental concluída. | Fluxo/gates definidos; bootstrap e decisões de entrega seguem abertos. |
| 12 | [ADR](phases/12-ADR/README.md) | Quatro ADRs aceitos e processo redigido; revisão concluída. | Aceitos possuem autoridade; propostas não foram promovidas. |

## Método por fase

1. Ler decisões, revisão anterior e pendências aplicáveis.
2. Redigir documentos com responsabilidades, limites, requisitos, estados e critérios de verificação pertinentes.
3. Vincular requisitos a decisões; rotular novas escolhas como propostas.
4. Validar referências, coerência e cobertura.
5. Registrar lacunas e resultado da revisão antes de avançar.

A sequência é documental. Não se presume que uma fase com texto pronto tenha seus riscos técnicos resolvidos. A revisão pode liberar a próxima redação e, ao mesmo tempo, manter bloqueada uma escolha de implementação.

## Convenções

- `draft-reviewed`: redigido e revisado editorialmente, sem aprovação implícita de novas escolhas.
- `planned`: escopo organizado; documentos técnicos ainda não produzidos.
- `legacy-unreviewed`: material anterior que não deve comandar execução.
- `DEC-xxx`: decisão no registro canônico.
- `FR-xxx`, `NFR-xxx`, `GOAL-xxx`: requisitos e objetivos da nova Fase 1.
- `OPEN-xxx`: decisão ou validação pendente.

## Próxima execução

Sequência documental concluída. Próximo passo: resolver pendências em [TODO_ARCHITECTURE.md](TODO_ARCHITECTURE.md), aprovar recorte de MVP e preparar o bootstrap reproduzível antes da implementação.

## Antes de desenvolver

Documentação é necessária, mas não basta: o módulo a implementar precisa de contrato, critérios de teste e resolução das pendências que alterem seu comportamento. A disponibilidade real de OBD/áudio e o fluxo automático Android exigem validação específica.
