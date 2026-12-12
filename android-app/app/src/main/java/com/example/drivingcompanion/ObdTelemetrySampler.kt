package com.example.drivingcompanion

enum class PidSupport { SUPPORTED, UNSUPPORTED, UNKNOWN }

/** Pages that failed to answer remain unknown; a missing extension bit proves later pages unsupported. */
data class Mode01Catalog(val pages: Map<Int, Set<Int>>) {
    fun support(pid: Int): PidSupport {
        require(pid in 1..0x60)
        val targetBase = ((pid - 1) / 32) * 32
        var base = 0
        while (base < targetBase) {
            val page = pages[base] ?: return PidSupport.UNKNOWN
            if (base + 32 !in page) return PidSupport.UNSUPPORTED
            base += 32
        }
        val page = pages[targetBase] ?: return PidSupport.UNKNOWN
        return if (pid in page) PidSupport.SUPPORTED else PidSupport.UNSUPPORTED
    }
}

/** Qualified acquisition. Connection lifecycle belongs to the caller; cached samples retain their age. */
class ObdTelemetrySampler(
    private val client: Elm327Client,
    private val elapsedRealtimeMs: () -> Long,
    private val epochMs: () -> Long,
    private val simulated: Boolean = false
) {
    private val cachedReadings = mutableMapOf<VehicleSignal, QualifiedReading>()

    // Per-connection state. Keep confirmed pages while retrying only the missing extension.
    private var scheduledCatalog = Mode01Catalog(emptyMap())
    private var lastDiscoveryMs: Long? = null
    private var retryMs = 0L

    suspend fun scheduledCatalog(): Mode01Catalog {
        val previous = scheduledCatalog
        val last = lastDiscoveryMs
        if (last != null) {
            if (retryMs == 0L) return previous
            val elapsed = elapsedRealtimeMs() - last
            if (elapsed in 0 until retryMs) return previous
        }
        val next = discoverFrom(previous)
        lastDiscoveryMs = elapsedRealtimeMs()
        retryMs = when {
            next.support(0x60) != PidSupport.UNKNOWN -> 0L
            next.pages.size > previous.pages.size || last == null -> 2_500L
            else -> (retryMs * 2).coerceAtMost(15_000L)
        }
        scheduledCatalog = next
        return next
    }

    suspend fun discover(): Mode01Catalog = discoverFrom(Mode01Catalog(emptyMap()))

    private suspend fun discoverFrom(previous: Mode01Catalog): Mode01Catalog {
        val pages = previous.pages.toMutableMap()
        for (base in listOf(0x00, 0x20, 0x40)) {
            if (base in pages) continue
            if (base != 0 && base !in pages[base - 0x20].orEmpty()) break
            val command = "01" + base.toString(16).uppercase().padStart(2, '0')
            val supported = ObdMode01.supportedPids(base, client.request(command)) ?: break
            pages[base] = supported
        }
        return Mode01Catalog(pages)
    }

    suspend fun readOnce(catalog: Mode01Catalog): TelemetrySnapshot {
        val readings = mutableMapOf<VehicleSignal, QualifiedReading>()
        for (spec in specs) {
            readings[spec.signal] = readSignal(catalog, spec)
        }
        readings[VehicleSignal.BOOST_BAR] = deriveBoost(readings)
        return TelemetrySnapshot(readings)
    }

    /** Essential-first polling; unknown/unsupported signals are never queried. */
    suspend fun readScheduled(catalog: Mode01Catalog, schedule: ObdPollingSchedule): TelemetrySnapshot {
        for (spec in specs) {
            when (catalog.support(spec.pid)) {
                PidSupport.UNSUPPORTED -> cachedReadings[spec.signal] = QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.UNSUPPORTED)
                PidSupport.UNKNOWN -> cachedReadings[spec.signal] = QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.NO_SAMPLE)
                PidSupport.SUPPORTED -> Unit
            }
        }
        val due = schedule.dueSignals(catalog, elapsedRealtimeMs())
        for (signal in due) {
            val spec = specs.first { it.signal == signal }
            val reading = readSignal(catalog, spec)
            cachedReadings[signal] = reading
            schedule.record(signal, elapsedRealtimeMs(), reading is QualifiedReading.Measured)
        }
        val readings = cachedReadings.toMutableMap()
        readings[VehicleSignal.BOOST_BAR] = deriveBoost(readings)
        return TelemetrySnapshot(readings)
    }

    private suspend fun readSignal(catalog: Mode01Catalog, spec: SignalSpec): QualifiedReading =
        when (catalog.support(spec.pid)) {
            PidSupport.UNSUPPORTED -> QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.UNSUPPORTED)
            PidSupport.UNKNOWN -> QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.NO_SAMPLE)
            PidSupport.SUPPORTED -> {
                val command = "01" + spec.pid.toString(16).uppercase().padStart(2, '0')
                val response = client.request(command)
                when (ObdMode01.parse(spec.pid, spec.width, response)) {
                    is Mode01Response.Data -> {
                        val value = ObdMode01.decode(spec.pid, response)
                        if (value == null) QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.INVALID)
                        else QualifiedReading.Measured(spec.signal, value, elapsedRealtimeMs(), epochMs(),
                            if (simulated) TelemetrySource.SIMULATOR else TelemetrySource.OBD)
                    }
                    Mode01Response.NoData -> QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.NO_SAMPLE)
                    Mode01Response.Invalid -> QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.INVALID)
                    Mode01Response.AdapterError -> QualifiedReading.Unavailable(spec.signal, ReadingUnavailableReason.ERROR)
                }
            }
        }

    private fun deriveBoost(readings: Map<VehicleSignal, QualifiedReading>): QualifiedReading {
        val map = readings[VehicleSignal.MAP_KPA] as? QualifiedReading.Measured
        val ambient = readings[VehicleSignal.BAROMETRIC_PRESSURE_KPA] as? QualifiedReading.Measured
        if (map != null && ambient != null) {
            // A fresh MAP must not make an older ambient-pressure dependency look fresh.
            val oldest = if (map.observedAtElapsedRealtimeMs <= ambient.observedAtElapsedRealtimeMs) map else ambient
            return QualifiedReading.Measured(
                VehicleSignal.BOOST_BAR, (map.value - ambient.value) / 100.0,
                oldest.observedAtElapsedRealtimeMs, oldest.observedAtEpochMs,
                if (simulated) TelemetrySource.SIMULATOR_DERIVED else TelemetrySource.OBD_DERIVED
            )
        }
        val reasons = listOfNotNull(
            readings[VehicleSignal.MAP_KPA] as? QualifiedReading.Unavailable,
            readings[VehicleSignal.BAROMETRIC_PRESSURE_KPA] as? QualifiedReading.Unavailable
        ).map { it.reason }
        val reason = when {
            ReadingUnavailableReason.UNSUPPORTED in reasons -> ReadingUnavailableReason.UNSUPPORTED
            ReadingUnavailableReason.ERROR in reasons -> ReadingUnavailableReason.ERROR
            ReadingUnavailableReason.INVALID in reasons -> ReadingUnavailableReason.INVALID
            else -> ReadingUnavailableReason.NO_SAMPLE
        }
        return QualifiedReading.Unavailable(VehicleSignal.BOOST_BAR, reason)
    }

    private data class SignalSpec(val pid: Int, val signal: VehicleSignal, val width: Int)

    private val specs = listOf(
        SignalSpec(0x0B, VehicleSignal.MAP_KPA, 1),
        SignalSpec(0x33, VehicleSignal.BAROMETRIC_PRESSURE_KPA, 1),
        SignalSpec(0x5C, VehicleSignal.OIL_TEMPERATURE_C, 1),
        // PID 0142 measures control-module voltage; it is not battery state-of-charge.
        SignalSpec(0x42, VehicleSignal.BATTERY_VOLTAGE_V, 2),
        SignalSpec(0x0C, VehicleSignal.RPM, 2),
        SignalSpec(0x05, VehicleSignal.COOLANT_TEMPERATURE_C, 1),
        SignalSpec(0x0D, VehicleSignal.SPEED_KMH, 1),
        SignalSpec(0x2F, VehicleSignal.FUEL_LEVEL_PERCENT, 1),
        SignalSpec(0x46, VehicleSignal.AMBIENT_TEMPERATURE_C, 1)
    )
}
