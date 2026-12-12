import XCTest
@testable import DrivingCompanionCore

final class ObdMode01Tests: XCTestCase {
    func testDecodesCompactAndSpacedMode01Responses() {
        XCTAssertEqual(ObdMode01.decode(pid: 0x0C, response: "SEARCHING...\n410C1AF8"), 1726)
        XCTAssertEqual(ObdMode01.decode(pid: 0x05, response: "41 05 7B"), 83)
        XCTAssertEqual(ObdMode01.decode(pid: 0x5C, response: "41 5C 82"), 90)
        XCTAssertEqual(ObdMode01.decode(pid: 0x42, response: "41 42 35 E8"), 13.8)
        XCTAssertEqual(ObdMode01.decode(pid: 0x0B, response: "410B78"), 120)
        XCTAssertEqual(ObdMode01.decode(pid: 0x33, response: "41 33 65"), 101)
    }

    func testDistinguishesNoDataAdapterErrorsAndMalformedFrames() {
        XCTAssertEqual(ObdMode01.parse(pid: 0x5C, dataBytes: 1, response: "NO DATA"), .noData)
        XCTAssertEqual(ObdMode01.parse(pid: 0x5C, dataBytes: 1, response: "UNABLE TO CONNECT"), .adapterError)
        XCTAssertEqual(ObdMode01.parse(pid: 0x0C, dataBytes: 2, response: "410C1A"), .invalid)
        XCTAssertEqual(ObdMode01.parse(pid: 0x0C, dataBytes: 2, response: "410C1AFG"), .invalid)
        XCTAssertNil(ObdMode01.decode(pid: 0x0C, response: "NO DATA"))
        XCTAssertNil(ObdMode01.decode(pid: 0x0C, response: "410C1A"))
        XCTAssertNil(ObdMode01.decode(pid: 0x0C, response: "410D1AF8"))
    }

    func testRejectsConflictingFramesAndAcceptsIdenticalDuplicates() {
        XCTAssertEqual(
            ObdMode01.parse(pid: 0x0C, dataBytes: 2, response: "410C1AF8\n410C1AF9"),
            .invalid
        )
        XCTAssertEqual(
            ObdMode01.parse(pid: 0x0C, dataBytes: 2, response: "410C1AF8\n410C1AF8"),
            .data([0x1A, 0xF8])
        )
    }

    func testPerformanceSignalsAndUnits() {
        XCTAssertEqual(VehicleSignal.speedKmh.unit, "km/h")
        XCTAssertEqual(VehicleSignal.fuelLevelPercent.unit, "%")
        XCTAssertEqual(VehicleSignal.ambientTemperatureC.unit, "°C")
        // Exercise the entire one-byte domain, including legitimate zero and negative temperatures.
        for byte in 0...255 {
            let hex = String(format: "%02x", byte)
            XCTAssertEqual(ObdMode01.decode(pid: 0x0D, response: "41 0d \(hex)"), Double(byte))
            XCTAssertEqual(ObdMode01.decode(pid: 0x2F, response: "412F\(hex)"), Double(byte * 100) / 255)
            XCTAssertEqual(ObdMode01.decode(pid: 0x46, response: "4146\(hex)"), Double(byte - 40))
        }
    }

    func testPerformanceSignalsRequireOneUnambiguousByte() {
        for (pid, prefix) in [(0x0D, "410D"), (0x2F, "412F"), (0x46, "4146")] {
            for reply in ["NO DATA", "ERROR", prefix, prefix + "FF00", prefix + "GG",
                          prefix + "00\n" + prefix + "01"] {
                XCTAssertNil(ObdMode01.decode(pid: pid, response: reply))
            }
        }
    }

    func testMapsSupportBitmapInPidOrder() {
        XCTAssertEqual(ObdMode01.supportedPids(pageBase: 0x00, response: "410081000001"), [1, 8, 32])
        XCTAssertNil(ObdMode01.supportedPids(pageBase: 0x20, response: "NO DATA"))
        XCTAssertNil(ObdMode01.supportedPids(pageBase: 0x10, response: "411000000000"))
    }
}
