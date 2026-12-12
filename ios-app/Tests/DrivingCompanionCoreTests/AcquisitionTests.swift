import XCTest
@testable import DrivingCompanionCore

final class AcquisitionTests: XCTestCase {
    func testReadsOnlyAdvertisedSignalsAndPreservesTimeAndSource() async throws {
        let transport = Fixture([
            "0100": "410000080001", "010D": "410D00",
            "0120": "412000020001", "012F": "412FFF",
            "0140": "414004000000", "0146": "414600"
        ])
        let client = Elm327Client(transport: transport)
        _ = try await client.initialize()
        let snapshot = try await client.readSnapshot(simulated: true, elapsedMs: { 12 }, epochMs: { 99 })
        let commands = await transport.commands
        XCTAssertEqual(Array(commands.dropFirst(6)), ["0100", "010D", "0120", "012F", "0140", "0146"])
        for (signal, value) in [(VehicleSignal.speedKmh, 0.0), (.fuelLevelPercent, 100), (.ambientTemperatureC, -40)] {
            let sample = try XCTUnwrap(MeasuredReading(signal: signal, value: value,
                observedAtElapsedRealtimeMs: 12, observedAtEpochMs: 99, source: .demo))
            XCTAssertEqual(snapshot.reading(signal, nowElapsedRealtimeMs: 14, maximumAgeMs: 2), .measured(sample))
            XCTAssertEqual(snapshot.reading(signal, nowElapsedRealtimeMs: 15, maximumAgeMs: 2), .stale(sample, ageMs: 3))
            XCTAssertEqual(snapshot.reading(signal, nowElapsedRealtimeMs: 11, maximumAgeMs: 2), .unavailable(signal, .invalid))
        }
        XCTAssertEqual(snapshot.readings[.rpm], .unavailable(.rpm, .unsupported))
    }

    func testFailedExtensionDoesNotEraseEarlierSamplesOrClaimUnsupported() async throws {
        let transport = Fixture(["0100": "410000080001", "010D": "410D2A", "0120": "NO DATA"])
        let client = Elm327Client(transport: transport)
        _ = try await client.initialize()
        let snapshot = try await client.readSnapshot(simulated: true, elapsedMs: { 0 }, epochMs: { 0 })
        XCTAssertEqual(snapshot.readings[.fuelLevelPercent], .unavailable(.fuelLevelPercent, .noSample))
        XCTAssertEqual(snapshot.readings[.ambientTemperatureC], .unavailable(.ambientTemperatureC, .noSample))
        guard case .measured(let speed) = snapshot.readings[.speedKmh] else { return XCTFail() }
        XCTAssertEqual(speed.value, 42)
        let commands = await transport.commands
        XCTAssertEqual(Array(commands.dropFirst(6)), ["0100", "010D", "0120"])
    }

    func testNoExtensionAndDistinctFailureReasons() async throws {
        let transport = Fixture(["0100": "410008180000", "0105": "ERROR", "010C": "410C", "010D": "NO DATA"])
        let client = Elm327Client(transport: transport)
        _ = try await client.initialize()
        let snapshot = try await client.readSnapshot(simulated: true, elapsedMs: { 1 }, epochMs: { 1 })
        XCTAssertEqual(snapshot.readings[.fuelLevelPercent], .unavailable(.fuelLevelPercent, .unsupported))
        XCTAssertEqual(snapshot.readings[.coolantTemperatureC], .unavailable(.coolantTemperatureC, .error))
        XCTAssertEqual(snapshot.readings[.rpm], .unavailable(.rpm, .invalid))
        XCTAssertEqual(snapshot.readings[.speedKmh], .unavailable(.speedKmh, .noSample))
        let commands = await transport.commands
        XCTAssertEqual(Array(commands.dropFirst(6)), ["0100", "0105", "010C", "010D"])
    }

    func testRequiresHandshakeAndHonorsCancellationBeforeNextCommand() async throws {
        let transport = Fixture(["0100": "410000080000"], cancelAt: "0100")
        let client = Elm327Client(transport: transport)
        do {
            _ = try await client.readSnapshot(simulated: true, elapsedMs: { 0 }, epochMs: { 0 })
            XCTFail("Handshake required")
        } catch Elm327Error.notInitialized {}
        _ = try await client.initialize()
        let task = Task {
            try await client.readSnapshot(simulated: true, elapsedMs: { 0 }, epochMs: { 0 })
        }
        do {
            _ = try await task.value
            XCTFail("Cancelled pass must not publish a snapshot")
        } catch is CancellationError {}
        let commands = await transport.commands
        XCTAssertEqual(commands, ["ATI", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "0100"])
    }

    func testSuspendedTransportDoesNotAllowInterleavedCommands() async throws {
        let transport = PausedTransport()
        let client = Elm327Client(transport: transport)
        _ = try await client.initialize()
        let task = Task {
            try await client.readSnapshot(simulated: true, elapsedMs: { 0 }, epochMs: { 0 })
        }
        await transport.waitForRequest()
        do {
            _ = try await client.initialize()
            XCTFail("Setup cannot interrupt a pending read")
        } catch Elm327Error.busy {}
        do {
            _ = try await client.readSnapshot(simulated: true, elapsedMs: { 0 }, epochMs: { 0 })
            XCTFail("Overlapping read should fail")
        } catch Elm327Error.busy {}
        await transport.resume()
        let snapshot = try await task.value
        XCTAssertEqual(snapshot.readings[.rpm], .unavailable(.rpm, .unsupported))
        _ = try await client.initialize()
    }

    func testConflictingNoDataAndInvalidArguments() {
        XCTAssertNil(ObdMode01.decode(pid: 0x0D, response: "NO DATA\r\n410D00"))
        XCTAssertEqual(ObdMode01.parse(pid: -1, dataBytes: 1, response: ""), .invalid)
        XCTAssertEqual(ObdMode01.parse(pid: 0, dataBytes: 5, response: ""), .invalid)
    }
}

private actor Fixture: ObdCommandTransport {
    private let replies: [String: String]
    private let cancelAt: String?
    private(set) var commands: [String] = []

    init(_ replies: [String: String], cancelAt: String? = nil) {
        self.replies = replies
        self.cancelAt = cancelAt
    }

    func exchange(_ command: String) async throws -> String {
        commands.append(command)
        if command == cancelAt { withUnsafeCurrentTask { $0?.cancel() } }
        let reply = command == "ATI" ? "ELM327 v1.5" : (replies[command] ?? "OK")
        return "\(command)\r\n\(reply)\r\n>"
    }
}

private actor PausedTransport: ObdCommandTransport {
    private var waiting: CheckedContinuation<Void, Never>?
    private var reply: CheckedContinuation<String, Never>?

    func exchange(_ command: String) async throws -> String {
        if command == "ATI" { return "ELM327 v1.5" }
        guard command == "0100" else { return "OK" }
        guard reply == nil else { throw Elm327Error.identificationFailed }
        return await withCheckedContinuation { continuation in
            reply = continuation
            waiting?.resume()
            waiting = nil
        }
    }

    func waitForRequest() async {
        if reply == nil {
            await withCheckedContinuation { waiting = $0 }
        }
    }

    func resume() {
        reply?.resume(returning: "410000000000")
        reply = nil
    }
}
