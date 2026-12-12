import Foundation

/// A parsed Mode 01 response. `noData` does not establish that a PID is unsupported.
public enum Mode01Response: Equatable, Sendable {
    case data([UInt8])
    case noData
    case invalid
    case adapterError
}

/// Parses ELM327 Mode 01 replies when echo and headers are disabled.
public enum ObdMode01 {
    public static func parse(pid: Int, dataBytes: Int, response: String) -> Mode01Response {
        precondition((0...255).contains(pid) && (1...4).contains(dataBytes))

        let lines = response.components(separatedBy: .newlines)
            .map { $0.filter { !$0.isWhitespace }.uppercased() }
            .filter { !$0.isEmpty }

        if lines.contains(where: { ["?", "ERROR", "STOPPED", "UNABLETOCONNECT", "BUSERROR"].contains($0) }) {
            return .adapterError
        }

        let prefix = "41" + String(pid, radix: 16).uppercased().leftPadded(to: 2, with: "0")
        let matching = lines.filter { $0.hasPrefix(prefix) }
        guard !matching.isEmpty else {
            return lines.contains("NODATA") ? .noData : .invalid
        }

        let expectedLength = prefix.count + 2 * dataBytes
        guard matching.allSatisfy({ $0.count == expectedLength && $0.allSatisfy(\.isHexDigit) }) else {
            return .invalid
        }

        let frames = matching.compactMap { line -> [UInt8]? in
            var bytes: [UInt8] = []
            var index = line.index(line.startIndex, offsetBy: prefix.count)
            while index < line.endIndex {
                let next = line.index(index, offsetBy: 2)
                guard let byte = UInt8(line[index..<next], radix: 16) else { return nil }
                bytes.append(byte)
                index = next
            }
            return bytes
        }
        guard frames.count == matching.count, let first = frames.first,
              frames.allSatisfy({ $0 == first }) else { return .invalid }
        return .data(first)
    }

    /// Decodes the 32-bit support bitmap returned for PID pages 00, 20 and 40.
    public static func supportedPids(pageBase: Int, response: String) -> Set<Int>? {
        guard [0x00, 0x20, 0x40].contains(pageBase) else { return nil }
        guard case .data(let bytes) = parse(pid: pageBase, dataBytes: 4, response: response) else {
            return nil
        }
        return Set((1...32).compactMap { offset in
            let byte = bytes[(offset - 1) / 8]
            let mask = UInt8(1 << (7 - (offset - 1) % 8))
            return byte & mask != 0 ? pageBase + offset : nil
        })
    }

    /// Decodes standardized quantities used by the prototype.
    /// PID 42 is control-module voltage, not battery state of charge.
    public static func decode(pid: Int, response: String) -> Double? {
        let width: Int
        switch pid {
        case 0x0C, 0x42: width = 2
        case 0x05, 0x0B, 0x0D, 0x2F, 0x33, 0x46, 0x5C: width = 1
        default: return nil
        }
        guard case .data(let bytes) = parse(pid: pid, dataBytes: width, response: response) else {
            return nil
        }
        let a = Double(bytes[0])
        switch pid {
        case 0x0C: return (a * 256 + Double(bytes[1])) / 4 // RPM
        case 0x42: return (a * 256 + Double(bytes[1])) / 1000 // control-module voltage
        case 0x0D: return a // speed in km/h
        case 0x2F: return a * 100 / 255 // fuel level in percent
        case 0x05, 0x46, 0x5C: return a - 40 // coolant/ambient/oil temperature in °C
        case 0x0B, 0x33: return a // manifold/barometric pressure in kPa
        default: return nil
        }
    }
}

private extension String {
    func leftPadded(to length: Int, with character: Character) -> String {
        String(repeating: String(character), count: max(0, length - count)) + self
    }
}
