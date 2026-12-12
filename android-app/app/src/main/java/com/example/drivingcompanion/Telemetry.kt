package com.example.drivingcompanion

enum class VehicleSignal(val unit: String) {
    BOOST_BAR("bar"),
    OIL_TEMPERATURE_C("°C"),
    BATTERY_VOLTAGE_V("V"),
    RPM("rpm"),
    COOLANT_TEMPERATURE_C("°C"),
    SPEED_KMH("km/h"),
    FUEL_LEVEL_PERCENT("%"),
    AMBIENT_TEMPERATURE_C("°C"),
    MAP_KPA("kPa"),
    BAROMETRIC_PRESSURE_KPA("kPa")
}

enum class TelemetrySource { OBD, OBD_DERIVED, DEMO, SIMULATOR, SIMULATOR_DERIVED }

enum class ReadingUnavailableReason {
    NO_SAMPLE, UNSUPPORTED, PERMISSION_DENIED, DISCONNECTED, INVALID, ERROR
}

sealed interface QualifiedReading {
    val signal: VehicleSignal

    data class Measured(
        override val signal: VehicleSignal,
        val value: Double,
        val observedAtElapsedRealtimeMs: Long,
        val observedAtEpochMs: Long,
        val source: TelemetrySource
    ) : QualifiedReading {
        init {
            require(value.isFinite()) { "A telemetry value must be finite" }
            require(observedAtElapsedRealtimeMs >= 0 && observedAtEpochMs >= 0) {
                "Timestamps must be nonnegative"
            }
        }
    }

    data class Stale(val last: Measured, val ageMs: Long) : QualifiedReading {
        override val signal: VehicleSignal get() = last.signal
    }

    data class Unavailable(
        override val signal: VehicleSignal,
        val reason: ReadingUnavailableReason
    ) : QualifiedReading
}

/** The caller supplies the age policy; OPEN-008 has not approved a fixed timeout. */
data class TelemetrySnapshot(val readings: Map<VehicleSignal, QualifiedReading> = emptyMap()) {
    fun reading(signal: VehicleSignal, nowElapsedRealtimeMs: Long, maximumAgeMs: Long): QualifiedReading {
        require(nowElapsedRealtimeMs >= 0 && maximumAgeMs >= 0)
        val candidate = readings[signal] ?: return QualifiedReading.Unavailable(signal, ReadingUnavailableReason.NO_SAMPLE)
        require(candidate.signal == signal) { "Signal key and reading disagree" }
        return when (candidate) {
            is QualifiedReading.Measured -> {
                if (nowElapsedRealtimeMs < candidate.observedAtElapsedRealtimeMs) {
                    QualifiedReading.Unavailable(signal, ReadingUnavailableReason.INVALID)
                } else {
                    val ageMs = nowElapsedRealtimeMs - candidate.observedAtElapsedRealtimeMs
                    if (ageMs > maximumAgeMs) QualifiedReading.Stale(candidate, ageMs) else candidate
                }
            }
            is QualifiedReading.Stale -> candidate
            is QualifiedReading.Unavailable -> candidate
        }
    }
}
