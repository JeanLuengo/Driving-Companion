public enum VehicleSignal: Hashable, Sendable {
    case speedKmh, fuelLevelPercent, ambientTemperatureC
    case boostBar, oilTemperatureC, batteryVoltageV, rpm, coolantTemperatureC, mapKpa, barometricPressureKpa

    public var unit: String {
        switch self {
        case .boostBar: "bar"
        case .speedKmh: "km/h"
        case .fuelLevelPercent: "%"
        case .oilTemperatureC, .coolantTemperatureC, .ambientTemperatureC: "°C"
        case .batteryVoltageV: "V"
        case .rpm: "rpm"
        case .mapKpa, .barometricPressureKpa: "kPa"
        }
    }
}

public enum TelemetrySource: Sendable { case obd, obdDerived, demo }

public enum ReadingUnavailableReason: Sendable {
    case noSample, unsupported, permissionDenied, disconnected, invalid, error
}

public struct MeasuredReading: Equatable, Sendable {
    public let signal: VehicleSignal
    public let value: Double
    public let observedAtElapsedRealtimeMs: Int64
    public let observedAtEpochMs: Int64
    public let source: TelemetrySource

    public init?(
        signal: VehicleSignal, value: Double, observedAtElapsedRealtimeMs: Int64,
        observedAtEpochMs: Int64, source: TelemetrySource
    ) {
        guard value.isFinite, observedAtElapsedRealtimeMs >= 0, observedAtEpochMs >= 0 else { return nil }
        self.signal = signal
        self.value = value
        self.observedAtElapsedRealtimeMs = observedAtElapsedRealtimeMs
        self.observedAtEpochMs = observedAtEpochMs
        self.source = source
    }
}

public enum QualifiedReading: Equatable, Sendable {
    case measured(MeasuredReading)
    case stale(MeasuredReading, ageMs: Int64)
    case unavailable(VehicleSignal, ReadingUnavailableReason)

    public var signal: VehicleSignal {
        switch self {
        case .measured(let reading), .stale(let reading, _): reading.signal
        case .unavailable(let signal, _): signal
        }
    }
}

public struct TelemetrySnapshot: Sendable {
    public var readings: [VehicleSignal: QualifiedReading]

    public init(readings: [VehicleSignal: QualifiedReading] = [:]) {
        self.readings = readings
    }

    /** Age thresholds are supplied by the caller until OPEN-008 is decided. */
    public func reading(
        _ signal: VehicleSignal, nowElapsedRealtimeMs: Int64, maximumAgeMs: Int64
    ) -> QualifiedReading {
        guard nowElapsedRealtimeMs >= 0, maximumAgeMs >= 0 else { return .unavailable(signal, .invalid) }
        guard let candidate = readings[signal] else { return .unavailable(signal, .noSample) }
        guard candidate.signal == signal else { return .unavailable(signal, .invalid) }
        switch candidate {
        case .measured(let value):
            guard nowElapsedRealtimeMs >= value.observedAtElapsedRealtimeMs else {
                return .unavailable(signal, .invalid)
            }
            let age = nowElapsedRealtimeMs - value.observedAtElapsedRealtimeMs
            return age > maximumAgeMs ? .stale(value, ageMs: age) : candidate
        case .stale, .unavailable:
            return candidate
        }
    }
}
