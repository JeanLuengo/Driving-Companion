import Foundation

/// Minimal executable check for environments whose Swift Package Manager/XCTest is broken.
@main
struct CoreSmoke {
    static func main() async throws {
        precondition(ObdMode01.decode(pid: 0x0C, response: "SEARCHING...\n410C1AF8") == 1726)
        precondition(ObdMode01.decode(pid: 0x42, response: "414235E8") == 13.8)
        precondition(ObdMode01.parse(pid: 0x5C, dataBytes: 1, response: "NO DATA") == .noData)
        precondition(ObdMode01.parse(pid: 0x0C, dataBytes: 2, response: "410C1AF8\n410C1AF9") == .invalid)
        precondition(ObdMode01.supportedPids(pageBase: 0, response: "410081000001") == Set([1, 8, 32]))
        precondition(ObdMode01.decode(pid: 0x0D, response: "410D00") == 0)
        precondition(ObdMode01.decode(pid: 0x2F, response: "412FFF") == 100)
        precondition(ObdMode01.decode(pid: 0x46, response: "414600") == -40)
        let session = DrivingSessionState().reducing(.startRequested).reducing(.connectionRequested).reducing(.started)
        precondition(session.sessionActive)
        print("Swift core smoke OK")
    }
}
