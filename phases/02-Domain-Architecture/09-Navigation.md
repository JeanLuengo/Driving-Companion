> **LEGADO NÃO REVALIDADO — não normativo.** Este texto foi produzido antes da consolidação de 2026-09-08. Rótulos antigos como approved, accepted, canonical ou complete não representam aprovação atual. Consulte [DECISIONS.md](../../DECISIONS.md) e [plano vigente](../../DOCUMENTATION_PLAN.md). Conteúdo preservado para revisão futura.

---
document: Navigation
phase: 02-domain-architecture
status: approved
version: 0.1
---

# Navegação

Na primeira versão, Driving Companion delega rota e mapa a Google Maps ou Waze via intents Android. Essa decisão reduz escopo, evita automação de UI de terceiros e preserva a confiabilidade de fornecedores especializados.

Navegação é uma superfície separada da Home. O retorno ao aplicativo deve preservar o estado de sessão e não reinicializar OBD/mídia desnecessariamente.

Mapa próprio, MapLibre/OpenStreetMap, espelhamento de instruções ou apresentação “videogame” são possibilidades futuras; não são pré-requisitos para validar o produto. Qualquer integração posterior deve demonstrar permissão, segurança, latência e ganho claro de UX.
