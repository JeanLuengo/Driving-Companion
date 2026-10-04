import XCTest
@testable import DrivingCompanionCore

final class CoreTests: XCTestCase {
    func testSessionDoesNotInventCapabilities() {
        let starting = DrivingSessionState().reducing(.startRequested)
        XCTAssertEqual(starting.phase, .preparing)
        XCTAssertFalse(starting.sessionActive)
        XCTAssertEqual(starting.obd, .unavailable)
    }

    func testLateConnectionCannotReviveStoppedSession() {
        let stopped = DrivingSessionState()
            .reducing(.startRequested)
            .reducing(.connectionRequested)
            .reducing(.stopRequested)
            .reducing(.stopped)
            .reducing(.started)
        XCTAssertEqual(stopped.phase, .idle)
    }

    func testMissingAndOldTelemetryAreNotCurrent() {
        let signal = VehicleSignal.boostBar
        let missing = TelemetrySnapshot().reading(signal, nowElapsedRealtimeMs: 1000, maximumAgeMs: 500)
        XCTAssertEqual(missing, .unavailable(signal, .noSample))
        let measured = MeasuredReading(signal: signal, value: 0.8, observedAtElapsedRealtimeMs: 100, observedAtEpochMs: 1000, source: .obd)!
        let old = TelemetrySnapshot(readings: [signal: .measured(measured)])
            .reading(signal, nowElapsedRealtimeMs: 1001, maximumAgeMs: 900)
        XCTAssertEqual(old, .stale(measured, ageMs: 901))
    }

    func testNonFiniteTelemetryIsRejected() {
        XCTAssertNil(MeasuredReading(signal: .boostBar, value: .nan, observedAtElapsedRealtimeMs: 0, observedAtEpochMs: 0, source: .obd))
    }

    func testElm327Handshake() async throws {
        let transport = FakeTransport(responses: [
            "ATI": "ATI\rELM327 v1.5\r>",
            "ATE0": "ATE0\rOK\r>", "ATL0": "ATL0\rOK\r>",
            "ATS0": "ATS0\rOK\r>", "ATH0": "ATH0\rOK\r>", "ATSP0": "ATSP0\rOK\r>"
        ])
        let client = Elm327Client(transport: transport)
        let identity = try await client.initialize()
        XCTAssertEqual(identity.reportedVersion, "ELM327 v1.5")
    }
}

private actor FakeTransport: ObdCommandTransport {
    private let responses: [String: String]
    init(responses: [String: String]) { self.responses = responses }
    func exchange(_ command: String) async throws -> String { responses[command] ?? "?" }
}
