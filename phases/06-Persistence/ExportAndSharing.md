---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Exportação e compartilhamento

## Objetivo

Permitir que uma ocorrência excepcional e seu contexto sejam compartilhados com mecânico ou IA para análise posterior (DEC-028), sob ação explícita da pessoa usuária e sem envio automático.

## Fluxo

```mermaid
flowchart LR
  O[ocorrência consultada] --> S[seleção explícita]
  S --> R[revisar escopo e dados]
  R --> A[preparar artefato]
  A --> C[compartilhar com destino escolhido]
  C --> F[registrar ação local, se política permitir]
```

O aplicativo pode preparar um artefato legível/estruturado posteriormente, mas formato, destino, tamanho, anonimização, transporte e retenção fora do aparelho não estão decididos. “IA” neste requisito é um destinatário potencial de contexto, não uma autorização para integrar IA ou enviar dados a um serviço específico (OPEN-019).

## Conteúdo mínimo revisável

Antes de compartilhar, mostrar ocorrência, momento, contexto de sessão, métricas/evidência relevantes, unidades, qualidade, versão de regra e limitações. A pessoa usuária deve poder cancelar antes do compartilhamento. Dados pessoais, localização, identificadores do veículo, log integral e itens não relevantes devem ser excluídos por padrão até haver decisão explícita.

## Invariantes

- Exportar exige ação por ocorrência/escopo, nunca execução silenciosa.
- Exportar não altera a ocorrência original nem estende/reduz sua retenção.
- Falha de compartilhamento não apaga o contexto local.
- O artefato não deve se apresentar como diagnóstico profissional.

## Referências

[Ocorrências](ExceptionalOccurrences.md) · [Governança](DataGovernance.md) · [OPEN-014, OPEN-019](../../TODO_ARCHITECTURE.md)
