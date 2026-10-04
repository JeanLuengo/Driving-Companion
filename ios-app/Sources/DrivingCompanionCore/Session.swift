public enum ConnectionStatus: Equatable, Sendable {
    case unavailable, permissionRequired, ready, connecting, active, limited, failed
}

public enum SessionPhase: Equatable, Sendable {
    case idle, preparing, connecting, active, degraded, stopping, failed
}

public struct DrivingSessionState: Equatable, Sendable {
    public var phase: SessionPhase
    public var radio: ConnectionStatus
    public var obd: ConnectionStatus
    public var media: ConnectionStatus

    public init(
        phase: SessionPhase = .idle,
        radio: ConnectionStatus = .unavailable,
        obd: ConnectionStatus = .unavailable,
        media: ConnectionStatus = .unavailable
    ) {
        self.phase = phase
        self.radio = radio
        self.obd = obd
        self.media = media
    }

    public var sessionActive: Bool { phase == .active || phase == .degraded }

    public func reducing(_ event: SessionEvent) -> DrivingSessionState {
        var next = self
        switch event {
        case .radioChanged(let value): next.radio = value
        case .obdChanged(let value): next.obd = value
        case .mediaChanged(let value): next.media = value
        case .startRequested where phase == .idle || phase == .failed: next.phase = .preparing
        case .connectionRequested where phase == .preparing: next.phase = .connecting
        case .started where phase == .preparing || phase == .connecting: next.phase = .active
        case .startedLimited where phase == .preparing || phase == .connecting: next.phase = .degraded
        case .degraded where phase == .active: next.phase = .degraded
        case .recovered where phase == .degraded: next.phase = .active
        case .startFailed where phase == .preparing || phase == .connecting: next.phase = .failed
        case .stopRequested where phase != .idle && phase != .stopping: next.phase = .stopping
        case .stopped where phase == .stopping: next.phase = .idle
        default: break
        }
        return next
    }
}

public enum SessionEvent: Sendable {
    case radioChanged(ConnectionStatus)
    case obdChanged(ConnectionStatus)
    case mediaChanged(ConnectionStatus)
    case startRequested, connectionRequested, started, startedLimited
    case degraded, recovered, startFailed, stopRequested, stopped
}
