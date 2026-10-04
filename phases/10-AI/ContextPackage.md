---
phase: 10
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Pacote de contexto compartilhável

## Objetivo

Preparar informação legível/revisável para um destinatário escolhido, sem integrar esse destinatário ao app.

| Grupo | Conteúdo permitido quando relevante |
| --- | --- |
| ocorrência | instante, classificação e explicação com incerteza |
| evidência | métricas, unidades, qualidade, idade e contexto temporal limitado |
| perfil técnico | veículo/adaptador/app necessários à interpretação, minimizados |
| lógica | versão de regra/derivação |
| limites | dados ausentes, não suportados e aviso de não diagnóstico |

A pessoa usuária seleciona ocorrência, revisa campos e aciona o compartilhamento. Formato, anonimização e destino são OPEN-014/015/019. O pacote não inclui histórico inteiro, áudio, localização ou identificador pessoal por padrão.

## Referências
[Snapshots](../06-Persistence/SnapshotContract.md) · [Governança](../06-Persistence/DataGovernance.md)
