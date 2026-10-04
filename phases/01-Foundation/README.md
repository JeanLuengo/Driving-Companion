> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
phase: 01-foundation
status: complete
version: 0.1
---

# Fase 01 — Foundation

Esta fase transforma a conversa em uma base de produto e engenharia antes de qualquer código. Os doze documentos deste diretório são lidos nesta ordem. Os documentos de domínio detalhado (`DriverIntent`, `Health`, `Audio`, `Theme`, `Rule Engine` e persistência) pertencem à fase seguinte, pois dependem destas fronteiras.

| # | Documento | Pergunta que responde |
| --- | --- | --- |
| 00 | Constituição | Quais regras nunca podem ser violadas? |
| 01 | Visão | Que produto estamos construindo? |
| 02 | Objetivos | Como saberemos que ele funciona? |
| 03 | Glossário | O que cada conceito significa? |
| 04 | Requisitos funcionais | O que ele deve fazer? |
| 05 | Requisitos não funcionais | Como ele deve se comportar? |
| 06 | Filosofia | Como tomar decisões de produto? |
| 07 | Princípios de UX | Como comunicar sem distrair? |
| 08 | Arquitetura | Como as responsabilidades se conectam? |
| 09 | Stack | Quais tecnologias e limites foram escolhidos? |
| 10 | Android | Como a plataforma participa da sessão? |
| 11 | Sistema de UI | Como a linguagem visual é aplicada? |

## Critério de saída

Não iniciar implementação até que decisões abertas sejam registradas em `../../TODO_ARCHITECTURE.md` e cada módulo futuro consiga apontar para ao menos um requisito e uma fronteira arquitetural desta fase.
