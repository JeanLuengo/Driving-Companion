---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Retenção e limpeza

## Regra não negociável

O histórico regular fica disponível pelos últimos **10 dias** (DEC-027). Ocorrências excepcionais persistem além dessa janela (DEC-028). Cota de armazenamento, falha de escrita ou limpeza não podem substituir silenciosamente essas decisões.

## Política ainda a decidir

| Questão | Alternativas a avaliar | Estado |
| --- | --- | --- |
| fronteira de 10 dias | janela móvel por horas; dias locais de calendário | OPEN-013 |
| timezone e mudança de horário | gravar UTC e apresentar local; outras regras documentadas | OPEN-013 |
| granularidade | amostra bruta, agregada ou híbrida por necessidade | OPEN-013/015 |
| limpeza | transacional, agendada, ao iniciar sessão ou combinação | OPEN-013/015 |
| prazo de ocorrência | até exclusão do usuário; prazo definido; outra política | OPEN-014 |
| limite de ocorrências | sem limite, cota/arquivamento ou outro | OPEN-014 |
| falha por espaço insuficiente | degradar regular, preservar ocorrência, solicitar ação ou outra | decisão de produto/técnica |

O documento não escolhe entre alternativas. Uma proposta futura deve informar impacto em DEC-027–028, privacidade, armazenamento, exportação e comportamento offline antes de virar ADR.

## Regras de limpeza

- Limpeza de histórico regular deve ser verificável e registrar resultado técnico suficiente.
- Limpeza não pode alcançar ocorrências persistentes sem política e ação autorizadas.
- Exclusão solicitada pelo usuário deve distinguir histórico e ocorrências, explicando o alcance.
- Falha de limpeza não autoriza apagar o registro mais novo nem reduzir a janela sem informar o usuário.

## Casos de teste

Validar fronteira exata de corte depois de decidida, mudança de timezone, falta de espaço, interrupção durante limpeza, ocorrência ligada a dados que expiram e exclusão explícita. A aceitação exige provar 10 dias no comportamento real, não somente uma constante de configuração.

## Referências

[Histórico](HistoryModel.md) · [Ocorrências](ExceptionalOccurrences.md) · [OPEN-013–015](../../TODO_ARCHITECTURE.md)
