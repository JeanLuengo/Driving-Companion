# Driving Companion

**Solo project · Android prototype in development**

A mobile dashboard that brings music, an audio spectrum and supplemental vehicle telemetry into one driving-focused interface.

[Preview](#preview) · [Try the Android prototype](#try-the-android-prototype) · [Project layout](#project-layout) · [Português](#português)

## Preview

**Home · Audio spectrum, playback and vehicle indicators**

<img src="docs/home-preview.jpg" alt="Driving Companion Home showing an audio spectrum, music controls and three vehicle indicators" width="300">

*Development build preview. Features shown may differ from the checked-in demo.*

**Performance · Five-gauge landscape layout**

<img src="evidence/2026-10-01/poco-five-landscape-boost-v019.png" alt="Landscape performance dashboard with five gauges showing simulated OBD readings" width="900">

*Simulated OBD readings over USB, not measurements from a vehicle.*

## Try the Android prototype

- **Android:** Kotlin and Jetpack Compose. Start with the `demo` variant for simulated data without a vehicle.
- **Experimental:** the `real` variant has been exercised with a simulated protocol; physical OBD hardware and on-road use have not been validated.
- **iOS:** Swift core package only. No iOS app or public release yet.

See [Android setup](android-app/README.md), [build and test commands](MANUTENCAO.md) and the [implementation status](IMPLEMENTATION_PROGRESS.md).

## Project layout

| Area | What it contains |
| --- | --- |
| [android-app/](android-app/) | Android prototype and demo/experimental variants |
| [ios-app/](ios-app/) | Swift core package |
| [phases/](phases/) · [DECISIONS.md](DECISIONS.md) | Product specs and architecture decisions |
| [evidence/](evidence/) | Technical validation records, separate from the gallery |

## Português

**Projeto solo desenvolvido nas horas livres.** O Driving Companion reúne música, espectro de áudio e telemetria complementar em uma interface voltada à direção.

A primeira imagem mostra a **Home** de uma build de desenvolvimento. A segunda mostra o painel de **Performance em paisagem**, com leituras OBD simuladas via USB. Elas não representam medições de um veículo.

O protótipo Android usa Kotlin e Jetpack Compose. Comece pela variante `demo`, com dados simulados. A variante `real` é experimental e ainda não foi validada com adaptador OBD físico ou em direção real. No iOS, há apenas o núcleo Swift.

[Configuração do Android](android-app/README.md) · [Compilação e testes](MANUTENCAO.md) · [Estado da implementação](IMPLEMENTATION_PROGRESS.md)

<details>
<summary>Índice técnico completo e documentação anterior</summary>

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

As 12 fases de documentação foram redigidas e revisadas. Consulte o [progresso da implementação](IMPLEMENTATION_PROGRESS.md) para o estado atual e os próximos passos.

## Aplicativo Android

[android-app](android-app/README.md) contém o app Kotlin/Compose e Gradle Wrapper, com flavors `demo` e `real`. `demo` é o modo de demonstração, com estados simulados. `real` habilita o caminho experimental de integrações reais; foi exercitado em telefone com protocolo simulado, mas não foi validado com adaptador OBD físico e não deve ser tratado como funcionalidade pronta para uso.

Para compilar as variantes, executar testes unitários e lint, consulte [MANUTENCAO.md](MANUTENCAO.md). Os APKs debug são gerados em `android-app/app/build/outputs/apk/demo/debug/app-demo-debug.apk` e `android-app/app/build/outputs/apk/real/debug/app-real-debug.apk`.

Consulte o [checkpoint de implementação](IMPLEMENTATION_CHECKPOINT.md) para ambiente, comandos, artefatos e próximo passo.

Rascunho revisado não significa aprovação automática de novas decisões.

## Autoridade

DECISIONS governa a documentação derivada e o código. A constituição da Fase 1 organiza as decisões; não se sobrepõe a elas.

## Material anterior preservado

Os diretórios `docs/`, `specs/`, `adr/`, `phases/01-Foundation/` e `phases/02-Domain-Architecture/` contêm versões anteriores, marcadas como legado não revalidado. Não usar seus antigos rótulos de aprovação, requisitos ou escolhas como fonte normativa.

Os novos documentos ficam nos diretórios numerados indicados no plano.

</details>
