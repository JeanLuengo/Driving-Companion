# Driving Companion

[English](#english) · [Português (Brasil)](#português-brasil)

## English

Driving Companion is a solo side project for Android. It puts music, an audio visualizer, and supplemental vehicle readings on a single dashboard. The idea is to show what the app knows about the car without guessing when a reading isn't available.

**Status: in development.** Android has a working prototype built with Kotlin and Jetpack Compose. iOS currently has a Swift core package, but no app.

### In the app

**Home.** Audio visualizer, playback controls, and a few key readings in one place. This screenshot is from a development build; the checked-in demo may look different.

<img src="docs/home-preview.jpg" alt="Home dashboard with an audio visualizer, music controls, and three vehicle gauges" width="300">

**Performance.** The landscape layout shows five gauges for temperature, speed, engine, trip context, and fuel. The readings shown are simulated over USB, not measured from a vehicle.

<img src="evidence/2026-10-01/poco-five-landscape-boost-v019.png" alt="Landscape performance dashboard with five gauges and simulated OBD readings" width="900">

### Try the Android prototype

Start with the `demo` build to explore the interface without a vehicle or OBD adapter. The experimental `real` build has been tested with a simulator on a phone, but not with a physical OBD adapter or on the road.

[Android setup](android-app/README.md) · [Build and test instructions](MANUTENCAO.md) · [Implementation status](IMPLEMENTATION_PROGRESS.md)

### Explore the repository

- [Android app](android-app/) and [iOS core](ios-app/)
- [Product and architecture decisions](DECISIONS.md) and [documentation plan](DOCUMENTATION_PLAN.md)
- [Test and validation notes](evidence/) and [implementation checkpoint](IMPLEMENTATION_CHECKPOINT.md)

<details>
<summary>Full technical index</summary>

- [Product direction](phases/01-Product-DNA/README.md)
- [Architecture](phases/02-Architecture/README.md)
- [Android](phases/03-Android/README.md)
- [OBD](phases/04-OBD/README.md)
- [Domain engines](phases/05-Engines/README.md)
- [Persistence](phases/06-Persistence/README.md)
- [Design system](phases/07-Design-System/README.md)
- [Screen specifications](phases/08-Screen-Specifications/README.md)
- [Performance](phases/09-Performance/README.md)
- [AI](phases/10-AI/README.md)
- [Developer guide](phases/11-Developer-Guide/README.md)
- [Architecture decision records](phases/12-ADR/README.md)

[Open decisions](TODO_ARCHITECTURE.md) · [Implementation plan](REAL_IMPLEMENTATION_PLAN.md) · [Development workflow](SUBAGENT_WORKFLOW.md)

Use `DECISIONS.md` as the source of truth. Earlier material in `docs/`, `specs/`, `adr/` and the legacy foundation phases is kept for reference and has not been revalidated.

</details>

## Português (Brasil)

O Driving Companion é um projeto próprio para Android, que desenvolvo no tempo livre. Ele reúne música, visualização de áudio e dados complementares do carro em um só painel. A ideia é mostrar o que o app sabe sobre o veículo, sem inventar informações quando falta uma leitura.

**Status: em desenvolvimento.** O Android já tem um protótipo funcional feito em Kotlin e Jetpack Compose. No iOS, há um núcleo em Swift, mas ainda não há aplicativo.

### O que o app mostra

**Tela inicial.** Espectro de áudio, controles de reprodução e algumas leituras do carro no mesmo painel. A captura é de uma versão de desenvolvimento; a demo disponível no repositório pode ter diferenças.

<img src="docs/home-preview.jpg" alt="Tela inicial com espectro de áudio, controles de música e três mostradores" width="300">

**Performance.** O painel em paisagem reúne cinco mostradores: temperatura, velocidade, motor, dados da viagem e combustível. Os valores da captura foram simulados via USB; não são medições de um carro.

<img src="evidence/2026-10-01/poco-five-landscape-boost-v019.png" alt="Painel de performance em paisagem com cinco mostradores e dados OBD simulados" width="900">

### Como testar o protótipo Android

Comece pela versão `demo` para explorar a interface sem precisar de carro nem adaptador OBD. A versão experimental `real` já foi testada no celular com um simulador, mas ainda não foi validada com um adaptador OBD físico nem em trânsito.

[Configuração para Android](android-app/README.md) · [Como compilar e rodar os testes](MANUTENCAO.md) · [Estado da implementação](IMPLEMENTATION_PROGRESS.md)

### Como navegar pelo repositório

- [Aplicativo Android](android-app/) e [núcleo iOS](ios-app/)
- [Decisões de produto e arquitetura](DECISIONS.md) e [plano da documentação](DOCUMENTATION_PLAN.md)
- [Registros de testes e validação](evidence/) e [checkpoint de implementação](IMPLEMENTATION_CHECKPOINT.md)

<details>
<summary>Índice técnico completo</summary>

- [Visão do produto](phases/01-Product-DNA/README.md)
- [Arquitetura](phases/02-Architecture/README.md)
- [Android](phases/03-Android/README.md)
- [OBD](phases/04-OBD/README.md)
- [Motores de domínio](phases/05-Engines/README.md)
- [Persistência](phases/06-Persistence/README.md)
- [Sistema de design](phases/07-Design-System/README.md)
- [Especificações das telas](phases/08-Screen-Specifications/README.md)
- [Desempenho](phases/09-Performance/README.md)
- [IA](phases/10-AI/README.md)
- [Guia de desenvolvimento](phases/11-Developer-Guide/README.md)
- [Registros de decisões de arquitetura](phases/12-ADR/README.md)

[Decisões em aberto](TODO_ARCHITECTURE.md) · [Plano de implementação](REAL_IMPLEMENTATION_PLAN.md) · [Fluxo de desenvolvimento](SUBAGENT_WORKFLOW.md)

O arquivo `DECISIONS.md` reúne as decisões vigentes. Os materiais em `docs/`, `specs/`, `adr/` e nas fases iniciais antigas foram preservados para consulta e não passaram por uma nova validação.

</details>
