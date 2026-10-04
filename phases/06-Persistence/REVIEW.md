# Revisão da Fase 6 — Persistência

Data: 2026-09-08. Resultado: sete documentos redigidos e revisão de consistência concluída. A fase conserva as exigências de produto de histórico regular por 10 dias e ocorrências excepcionais persistentes; não implementa banco, exporta dados ou define política legal/privacidade.

## Entregas

| Documento | Pergunta respondida |
| --- | --- |
| [HistoryModel](HistoryModel.md) | O que distingue histórico regular da ocorrência persistente? |
| [ExceptionalOccurrences](ExceptionalOccurrences.md) | Qual evidência uma ocorrência deve preservar? |
| [SnapshotContract](SnapshotContract.md) | Como manter contexto interpretável sem fechar esquema? |
| [RetentionPolicy](RetentionPolicy.md) | O que já é obrigatório e qual corte ainda precisa de decisão? |
| [StorageBoundary](StorageBoundary.md) | Como engines/UI dependem de contratos, não de banco? |
| [ExportAndSharing](ExportAndSharing.md) | Como compartilhar explicitamente sem envio automático? |
| [DataGovernance](DataGovernance.md) | Quais limites de minimização e privacidade faltam fechar? |

## Invariantes confirmados

- Histórico regular: últimos 10 dias (DEC-027), sem TTL/cota silenciosos.
- Ocorrência excepcional: além da janela regular, com contexto revisável/compartilhável (DEC-028).
- Qualidade, unidade, idade, perfil e incerteza acompanham evidência persistida.
- Falha de escrita não derruba sessão/UI e não se disfarça de sucesso.
- Exportação é selecionada e revisada pela pessoa usuária; IA não é integração aprovada.

## Pendências preservadas

OPEN-013 (corte e resolução), OPEN-014 (classificação, retenção e exclusão de ocorrências), OPEN-015 (banco/buffer/exportação) e OPEN-019 (privacidade/IA) seguem abertos. Não foram escolhidos Ring Buffer, Room, SQLite, formato JSON/CSV/PDF, criptografia, backup, TTL alternativo, geolocalização ou serviço de IA.

## Verificação documental

- Os sete documentos do escopo existem e o README os indexa.
- DEC-027 e DEC-028 aparecem como requisitos imutáveis, não como sugestões legadas.
- Histórico e ocorrência possuem ciclos de vida e limites distintos.
- O modelo respeita qualidade OBD e separa evento candidato de persistência/notificação.

## Limite e próximo trabalho

A Fase 6 fornece contratos para uma proposta de armazenamento, mas não autoriza sua implementação até os itens abertos receberem decisão/evidência. A próxima fase pode definir Design System sem alterar a semântica das engines ou dos dados.
