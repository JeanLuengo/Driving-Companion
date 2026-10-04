---
phase: 10
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Requisitos para eventual integração

Uma proposta futura precisa documentar: problema que IA resolve melhor que regras, dados mínimos, provedor/modelo, execução local/remota, consentimento, custo, latência, disponibilidade offline, retenção, exclusão, segurança, avaliação de qualidade e fallback.

## Gates

1. Nova decisão do proprietário aprova o caso de uso.
2. Política de dados e destinatário são compreensíveis antes do envio.
3. Dataset de avaliação cobre dados ausentes, incorretos e perfis diferentes.
4. Saída comunica incerteza e não se apresenta como diagnóstico profissional.
5. Falha/indisponibilidade não bloqueia Home, Health ou histórico.
6. Nenhuma resposta de IA controla veículo, OBD ou notificação séria automaticamente.

Sem esses gates, IA permanece fora da implementação.

## Referências
[Limite](ScopeBoundary.md) · [Segurança](SafetyAndPrivacy.md) · [OPEN-019–021](../../TODO_ARCHITECTURE.md)
