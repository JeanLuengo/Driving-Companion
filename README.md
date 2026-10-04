# Driving Companion

Documentação de um modo de direção para Android e iOS, centrado em música, telemetria complementar e interpretação de saúde do veículo.

## Comece aqui

1. [DECISIONS.md](DECISIONS.md) — fonte da verdade.
2. [Plano das 12 fases](DOCUMENTATION_PLAN.md) — sequência, critérios e estado real.
3. [Fase 1 — Product DNA](phases/01-Product-DNA/README.md) — oito documentos redigidos e revisados editorialmente.
4. [Fase 2 — Arquitetura](phases/02-Architecture/README.md) — nove documentos redigidos e revisados editorialmente.
5. [Fase 3 — Android](phases/03-Android/README.md) — oito documentos redigidos e revisados editorialmente.
6. [Fase 4 — OBD](phases/04-OBD/README.md) — sete documentos redigidos e revisados editorialmente.
7. [Fase 5 — Engines](phases/05-Engines/README.md) — sete documentos redigidos e revisados editorialmente.
8. [Fase 6 — Persistência](phases/06-Persistence/README.md) — sete documentos redigidos e revisados editorialmente.
9. [Fase 7 — Design System](phases/07-Design-System/README.md) — seis documentos redigidos e revisados editorialmente.
10. [Fase 8 — Especificações das telas](phases/08-Screen-Specifications/README.md) — sete documentos redigidos e revisados editorialmente.
11. [Fase 9 — Performance](phases/09-Performance/README.md) — cinco documentos redigidos e revisados editorialmente.
12. [Fase 10 — AI](phases/10-AI/README.md) — quatro documentos redigidos e revisados editorialmente.
13. [Fase 11 — Developer Guide](phases/11-Developer-Guide/README.md) — cinco documentos redigidos e revisados editorialmente.
14. [Fase 12 — ADR](phases/12-ADR/README.md) — quatro ADRs aceitos e processo revisado.
15. [Pendências](TODO_ARCHITECTURE.md) — escolhas e validações ainda necessárias.
16. [Plano de implementação real](REAL_IMPLEMENTATION_PLAN.md) — sistemas, stack, etapas, checkpoints e validações para sair do protótipo.
17. [Trabalho paralelo](SUBAGENT_WORKFLOW.md) — seis frentes Luna de tarefas delimitadas e critérios de integração.

## Estado

As 12 fases foram redigidas e revisadas. O Android tem um app Kotlin/Compose em flavors demo e real experimental. No iOS, há somente o pacote Swift core; ainda não existe app iOS. Consulte o [progresso da implementação](IMPLEMENTATION_PROGRESS.md) para o estado atual e próximos passos.

## Aplicativo Android

[android-app](android-app/README.md) contém o app Kotlin/Compose e Gradle Wrapper, com flavors `demo` e `real`. `demo` é o modo de demonstração, com estados simulados. `real` habilita o caminho experimental de integrações reais; ainda não foi validado em um telefone e não deve ser tratado como funcionalidade pronta para uso.

Para compilar as variantes, executar testes unitários e lint, consulte [MANUTENCAO.md](MANUTENCAO.md). Os APKs debug são gerados em `android-app/app/build/outputs/apk/demo/debug/app-demo-debug.apk` e `android-app/app/build/outputs/apk/real/debug/app-real-debug.apk`.

Consulte o [checkpoint de implementação](IMPLEMENTATION_CHECKPOINT.md) para ambiente, comandos, artefatos e próximo passo.

Não há validação em telefone da variante `real` ou execução agendada nesta entrega. Rascunho revisado não significa aprovação automática de novas decisões.

## Autoridade

DECISIONS governa a documentação derivada e o código. A constituição da Fase 1 organiza as decisões; não se sobrepõe a elas.

## Material anterior preservado

Os diretórios `docs/`, `specs/`, `adr/`, `phases/01-Foundation/` e `phases/02-Domain-Architecture/` contêm versões anteriores, marcadas como legado não revalidado. Não usar seus antigos rótulos de aprovação, requisitos ou escolhas como fonte normativa.

Os novos documentos ficam nos diretórios numerados indicados no plano. Nada foi publicado no GitHub.
