# Revisão da Fase 1 — Product DNA

Data: 2026-09-08. Resultado: oito documentos redigidos e revisão de consistência concluída; decisões abertas permanecem registradas. Não houve teste de aplicativo nem hardware.

## Cobertura de decisões

| Decisões | Documentos principais |
| --- | --- |
| DEC-001–002 | Constituição; Filosofia |
| DEC-003–006 | Visão; FR-001–003 |
| DEC-007–012 | Visão; UX; FR-004–007; NFR-001–002 |
| DEC-013–019 | UX; FR-008–012; NFR-003 |
| DEC-020–023 | Constituição; Glossário; FR-013–015; NFR-004/007 |
| DEC-024–026 | Objetivos; FR-016–017; NFR-005 |
| DEC-027–028 | Constituição; FR-018–020; NFR-006 |
| DEC-029–032 | Índice desta fase; plano das 12 fases; índice da Fase 2 |

## Correções em relação ao material anterior

- DECISIONS tem precedência sobre a constituição derivada.
- A Fase 1 possui oito documentos e a Fase 2 possui nove documentos de arquitetura.
- Retenção regular é de 10 dias; persistência apenas de eventos não substitui esse requisito.
- A restrição de velocidade/RPM é aplicada à Home.
- Números de FPS, latência e consumo não foram promovidos a metas aprovadas.
- Fórmulas, limiares, bibliotecas e políticas de fallback continuam pendentes.
- Nenhuma proibição geral de notificações elimina o Coach ou alertas solicitados.

## Pendências

Ver [registro central](../../TODO_ARCHITECTURE.md). As lacunas não impedem continuar a redação da arquitetura; impedem tratar contratos dependentes delas como definitivos.

## Verificação documental

Os oito nomes correspondem a DEC-031. A hierarquia da Home, independência do espectro, separação Intent/Health e retenção aparecem nos requisitos e nos critérios de revisão. Os links locais e os identificadores de decisão são verificados na entrega.

Verificação executada: 27 arquivos Markdown vigentes, oito documentos fundamentais, 20 requisitos funcionais com identificadores únicos, nenhum link local quebrado e nenhuma referência DEC fora de DEC-001–032. Os 63 arquivos legados receberam aviso não normativo, preservando seu conteúdo. Existem 12 diretórios da sequência vigente e dois diretórios de fases anteriores preservados.

## Limite do resultado

“Revisada” significa consistência com a fonte atual, não homologação pelo proprietário. Documentos legados não foram tecnicamente reconciliados: foram identificados como não normativos para evitar reintroduzir suas suposições.
