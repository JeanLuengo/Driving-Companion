import Foundation

public protocol ObdCommandTransport: Sendable {
    func exchange(_ command: String) async throws -> String
}

public struct Elm327Identity: Equatable, Sendable {
    public let reportedVersion: String
}

public enum Elm327Error: Error, Equatable {
    case busy, notInitialized
    case identificationFailed
    case setupFailed(String)
}

public actor Elm327Client {
    private let transport: any ObdCommandTransport
    // Actor isolation alone does not serialize exchanges across suspension points.
    private var busy = false
    private var initialized = false

    public init(transport: any ObdCommandTransport) {
        self.transport = transport
    }

    public func initialize() async throws -> Elm327Identity {
        guard !busy else { throw Elm327Error.busy }
        busy = true
        initialized = false
        defer { busy = false }
        try Task.checkCancellation()
        let identity = Elm327Response.clean(command: "ATI", raw: try await transport.exchange("ATI"))
        guard !identity.isEmpty, identity != "?", identity != "ERROR" else {
            throw Elm327Error.identificationFailed
        }
        for command in ["ATE0", "ATL0", "ATS0", "ATH0", "ATSP0"] {
            try Task.checkCancellation()
            let response = Elm327Response.clean(command: command, raw: try await transport.exchange(command))
            guard response == "OK" else { throw Elm327Error.setupFailed(command) }
        }
        try Task.checkCancellation()
        initialized = true
        return Elm327Identity(reportedVersion: identity)
    }

    /// One bounded pass over advertised signals. Create a new client for each connection.
    public func readSnapshot(
        simulated: Bool,
        elapsedMs: @Sendable () -> Int64,
        epochMs: @Sendable () -> Int64
    ) async throws -> TelemetrySnapshot {
        guard !busy else { throw Elm327Error.busy }
        guard initialized else { throw Elm327Error.notInitialized }
        busy = true
        defer { busy = false }

        var readings: [VehicleSignal: QualifiedReading] = [:]
        var pageFailure: ReadingUnavailableReason?
        for base in [0, 0x20, 0x40] {
            let reply = try await mode01(base)
            guard let supported = ObdMode01.supportedPids(pageBase: base, response: reply) else {
                pageFailure = ObdMode01.parse(pid: base, dataBytes: 4, response: reply).failure
                break
            }
            for item in Mode01Signal.allCases where ((base + 1)...(base + 32)).contains(item.rawValue) {
                guard supported.contains(item.rawValue) else {
                    readings[item.signal] = .unavailable(item.signal, .unsupported)
                    continue
                }
                let raw = try await mode01(item.rawValue)
                let response = ObdMode01.parse(pid: item.rawValue, dataBytes: item.width, response: raw)
                if case .data(let bytes) = response, let value = item.decode(bytes),
                   let sample = MeasuredReading(
                       signal: item.signal, value: value, observedAtElapsedRealtimeMs: elapsedMs(),
                       observedAtEpochMs: epochMs(), source: simulated ? .demo : .obd
                   ) {
                    readings[item.signal] = .measured(sample)
                } else {
                    readings[item.signal] = .unavailable(item.signal, response.failure)
                }
            }
            if !supported.contains(base + 32) { break }
        }
        for item in Mode01Signal.allCases where readings[item.signal] == nil {
            readings[item.signal] = .unavailable(item.signal, pageFailure ?? .unsupported)
        }
        try Task.checkCancellation()
        return TelemetrySnapshot(readings: readings)
    }

    private func mode01(_ pid: Int) async throws -> String {
        try Task.checkCancellation()
        let command = String(format: "01%02X", pid)
        let raw = try await transport.exchange(command)
        try Task.checkCancellation()
        return Elm327Response.clean(command: command, raw: raw)
    }
}

public enum Elm327Response {
    public static func clean(command: String, raw: String) -> String {
        let normalized = command.filter { !$0.isWhitespace }.uppercased()
        return raw.replacingOccurrences(of: ">", with: " ")
            .split(whereSeparator: { $0.isNewline })
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty && $0.filter { !$0.isWhitespace }.uppercased() != normalized }
            .joined(separator: "\n")
            .trimmingCharacters(in: .whitespaces)
    }
}

private extension Mode01Response {
    var failure: ReadingUnavailableReason {
        switch self {
        case .noData: .noSample
        case .adapterError: .error
        case .invalid, .data: .invalid
        }
    }
}
