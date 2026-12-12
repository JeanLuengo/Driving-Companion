# iOS — núcleo inicial

Este pacote Swift 6 cobre sessão, telemetria qualificada, handshake ELM327 e uma passagem de aquisição Mode 01 por transporte injetado. É a primeira fatia testável para o app iOS de DEC-033; ainda não é um aplicativo instalável.

```bash
swift test
```

## Aquisição somente leitura

Instancie um `Elm327Client` por conexão, execute `initialize()` e chame `readSnapshot(simulated:elapsedMs:epochMs:)` com a origem e relógios em milissegundos. O transporte fornece uma resposta completa por comando e deve implementar timeout, cancelamento de I/O e fechamento. Atores rejeitam sobreposição com `busy`. Cancelamento é conferido entre comandos e antes de publicar o resultado. Descarte o cliente ao perder a conexão.

- Descobre páginas 00/20/40 anunciadas na mesma passagem. Consulta apenas sinais anunciados entre 05, 0B, 0C, 0D, 2F, 33, 42, 46 e 5C. A tensão 42 é a do módulo de controle.
- Use `TelemetrySnapshot.reading(_:nowElapsedRealtimeMs:maximumAgeMs:)` para reavaliar idade. Simulação usa `.demo`. Falta de resposta, falha do adaptador, frame inválido e ausência comprovada têm motivos distintos.
- Não há agendamento contínuo, derivação de BOOST, transporte físico nem aplicativo iOS neste pacote. Não use descoberta a cada tick de UI.

A CI usa SwiftPM, build release e smoke no Linux e uma verificação separada do pacote no macOS e no SDK iOS Simulator. Confira [resultados por revisão](../IMPLEMENTATION_PROGRESS.md).

## Histórico local do Mac com Command Line Tools

- `swiftc -sdk /Library/Developer/CommandLineTools/SDKs/MacOSX26.5.sdk -typecheck Sources/DrivingCompanionCore/*.swift` conclui com sucesso.
- `swift test` não inicia: o `swift-package` do Command Line Tools falha por incompatibilidade de símbolo no framework `BuildServerProtocol`.
- XCTest não está disponível no Command Line Tools instalado, então os testes não podem ser executados neste ambiente.
- O smoke executável abaixo compilou e passou com o SDK macOS 26.5; ele cobre apenas contratos básicos e não substitui XCTest/iPhone.
- A validação completa ainda requer Xcode completo; a validação em iPhone também requer um dispositivo de referência.

```bash
smoke_dir=$(mktemp -d /tmp/driving-companion-smoke.XXXXXX)
swiftc -sdk /Library/Developer/CommandLineTools/SDKs/MacOSX26.5.sdk \
  Sources/DrivingCompanionCore/*.swift Smoke/CoreSmoke.swift -o "$smoke_dir/core-smoke"
"$smoke_dir/core-smoke"
```

Para criar e testar o aplicativo SwiftUI em iPhone, instalar Xcode completo, registrar um iPhone de referência e escolher um adaptador OBD compatível com BLE/Core Bluetooth ou MFi/External Accessory. O adaptador Bluetooth genérico atual ainda não foi identificado.

O requisito de espectro digital de áudio externo permanece no gate CP-0A. Este pacote não usa microfone nem simula áudio no build real.
