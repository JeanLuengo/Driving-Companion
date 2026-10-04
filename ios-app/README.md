# iOS — núcleo inicial

Este pacote Swift cobre os contratos de sessão, telemetria qualificada e handshake ELM327. É a primeira fatia testável para o app iOS de DEC-033; ainda não é um aplicativo instalável.

```bash
swift test
```

## Validação local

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
