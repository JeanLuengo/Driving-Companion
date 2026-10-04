---
phase: 8
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Tela de desempenho

## Objetivo

Concentrar telemetria detalhada de desempenho fora da Home (DEC-012), sem competir com o painel original ou prometer métricas não comprovadas.

## Conteúdo

A tela apresenta somente sinais `válidos` do perfil OBD e estados explicativos para sinais desejados porém ausentes/não testados. Catálogo, agrupamentos, escalas, histórico e gráficos dependem de OPEN-006–008/017.

| Estado | Resposta |
| --- | --- |
| sessão/OBD ativo | mostrar métricas qualificadas com unidade/idade |
| sinal não suportado | explicar limitação do perfil |
| leitura obsoleta | manter contexto/idade sem parecer atual |
| transporte caiu | preservar navegação e indicar reconexão/configuração |
| perfil não validado | orientar protocolo de validação, sem dashboard fictício |

Abrir esta tela não autoriza diagnóstico completo, salvo ação explícita que leve à tela de Health/diagnóstico. A Energy Bar/Intent pode estar presente apenas se o design futuro preservar sua semântica; não é obrigação desta tela.

## Aceitação

Não há velocidade/RPM adicionados por inferência, PID genérico tratado como universal, dado ausente convertido em zero ou afirmação mecânica sem Health/evidência.

## Referências
[Catálogo OBD](../04-OBD/SignalCatalog.md) · [Qualidade](../04-OBD/DataQuality.md) · [OPEN-006–008, OPEN-017](../../TODO_ARCHITECTURE.md)
