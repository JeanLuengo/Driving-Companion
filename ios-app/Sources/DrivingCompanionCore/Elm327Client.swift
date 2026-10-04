public protocol ObdCommandTransport: Sendable {
    func exchange(_ command: String) async throws -> String
}

public struct Elm327Identity: Equatable, Sendable {
    public let reportedVersion: String
}

public enum Elm327Error: Error, Equatable {
    case identificationFailed
    case setupFailed(String)
}

public actor Elm327Client {
    private let transport: any ObdCommandTransport

    public init(transport: any ObdCommandTransport) {
        self.transport = transport
    }

    public func initialize() async throws -> Elm327Identity {
        let identity = Elm327Response.clean(command: "ATI", raw: try await transport.exchange("ATI"))
        guard !identity.isEmpty, identity != "?", identity != "ERROR" else {
            throw Elm327Error.identificationFailed
        }
        for command in ["ATE0", "ATL0", "ATS0", "ATH0", "ATSP0"] {
            let response = Elm327Response.clean(command: command, raw: try await transport.exchange(command))
            guard response == "OK" else { throw Elm327Error.setupFailed(command) }
        }
        return Elm327Identity(reportedVersion: identity)
    }
}

public enum Elm327Response {
    public static func clean(command: String, raw: String) -> String {
        let normalized = command.filter { !$0.isWhitespace }.uppercased()
        return raw.replacingOccurrences(of: ">", with: " ")
            .split(whereSeparator: { $0 == "\r" || $0 == "\n" })
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty && $0.filter { !$0.isWhitespace }.uppercased() != normalized }
            .joined(separator: "\n")
            .trimmingCharacters(in: .whitespaces)
    }
}

import Foundation
