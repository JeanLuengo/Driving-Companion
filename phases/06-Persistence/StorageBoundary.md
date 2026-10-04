---
phase: 6
version: 0.1
status: draft-reviewed
updated: 2026-09-08
source: ../../DECISIONS.md
---

# Fronteira de armazenamento

## Objetivo

Isolar a persistência de histórico, ocorrências e exportação dos engines e da UI. Banco, ORM, arquivo, criptografia, backup, migração e transação são decisões posteriores; consumidores não dependem deles.

## Contratos lógicos

| Operação | Entrada | Resultado explícito |
| --- | --- | --- |
| gravar registro regular | snapshot qualificado | persistido, recusado, falhou ou adiado |
| gravar ocorrência | ocorrência + evidência | persistida, falhou ou exige ação de política |
| consultar | filtro e escopo autorizado | registros, vazio, limitado ou erro |
| limpar | regra de retenção aprovada | removidos, nenhum, falhou ou incompleto |
| preparar exportação | seleção explícita | artefato temporário, indisponível ou falhou |
| excluir | escopo confirmado pela pessoa usuária | removido, não encontrado ou falhou |

O resultado explícito evita que a UI presuma sucesso e que engines façam I/O direto. Falha de persistência não derruba a aquisição/sessão; ela deve ser observável e tratada conforme prioridade futura.

## Integridade e evolução

Cada item deve ter versão suficiente para leitura compatível ou explicação de incompatibilidade. Esquema de tabelas, chaves, índices, transações, criptografia em repouso e backups precisam de decisão técnica e de privacidade antes da implementação. Não registrar segredo de Bluetooth, conteúdo de outras aplicações ou permissões como telemetria.

## Referências

[Snapshot](SnapshotContract.md) · [Governança](DataGovernance.md) · [Arquitetura da Fase 2](../02-Architecture/Repository.md) · [OPEN-015, OPEN-019](../../TODO_ARCHITECTURE.md)
