---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Governança de dados

## Objetivo

Aplicar minimização e controle de dados ao histórico e compartilhamento, sem inventar uma política legal, conta de usuário, nuvem, criptografia ou integração de IA que não foi decidida.

## Princípios

1. Persistir somente contexto necessário à funcionalidade decidida: histórico regular, ocorrência excepcional e revisão/exportação autorizada.
2. Distinguir telemetria, metadados técnicos e dados pessoais; não coletar o último grupo por comodidade.
3. Exigir ação explícita para compartilhar e mostrar o escopo antes de sair do aparelho.
4. Prover exclusão e explicação de alcance quando a política operacional estiver aprovada.
5. Não tratar recurso local como automaticamente sincronizado, protegido por backup ou criptografado.

## Questões abertas

| Tema | Necessidade de decisão/evidência |
| --- | --- |
| dados identificáveis | quais campos existem e se são necessários |
| backup/restauração | comportamento local e serviço de plataforma escolhido |
| proteção em repouso | ameaça considerada, mecanismo e impacto de perda de chave |
| exportação | formato, destinatário, consentimento e retenção externa |
| IA | provedor, processamento, privacidade, custos e revogação |
| eliminação | escopo, confirmação, falha e efeito sobre ocorrência compartilhada |

Essas escolhas atravessam OPEN-014, OPEN-015 e OPEN-019 e devem virar documentação/ADR antes de implementação. Esta fase não substitui análise jurídica, política de privacidade ou avaliação de publicação.

## Referências

[Armazenamento](StorageBoundary.md) · [Exportação](ExportAndSharing.md) · [OPEN-014, OPEN-015, OPEN-019](../../TODO_ARCHITECTURE.md)
