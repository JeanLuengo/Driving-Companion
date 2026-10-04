package com.example.drivingcompanion

/** Provisional bench policy, not an approved vehicle cadence. Uses monotonic completion times. */
class ObdPollingSchedule(
    private val essentialIntervalMs: Long = 1_000,
    private val contextIntervalMs: Long = 2_500,
    private val maximumFailureIntervalMs: Long = 15_000
) {
    init {
        require(essentialIntervalMs > 0)
        require(contextIntervalMs >= essentialIntervalMs)
        require(maximumFailureIntervalMs >= contextIntervalMs)
    }

    private data class SignalPolicy(val pid: Int, val intervalMs: Long)
    private data class Attempt(val completedAtMs: Long, val intervalMs: Long)

    // Insertion order prioritizes essentials whenever several signals are due together.
    private val policies = linkedMapOf(
        VehicleSignal.MAP_KPA to SignalPolicy(0x0B, essentialIntervalMs),
        VehicleSignal.RPM to SignalPolicy(0x0C, essentialIntervalMs),
        VehicleSignal.SPEED_KMH to SignalPolicy(0x0D, essentialIntervalMs),
        VehicleSignal.BATTERY_VOLTAGE_V to SignalPolicy(0x42, essentialIntervalMs),
        VehicleSignal.BAROMETRIC_PRESSURE_KPA to SignalPolicy(0x33, contextIntervalMs),
        VehicleSignal.OIL_TEMPERATURE_C to SignalPolicy(0x5C, contextIntervalMs),
        VehicleSignal.COOLANT_TEMPERATURE_C to SignalPolicy(0x05, contextIntervalMs),
        VehicleSignal.FUEL_LEVEL_PERCENT to SignalPolicy(0x2F, contextIntervalMs),
        VehicleSignal.AMBIENT_TEMPERATURE_C to SignalPolicy(0x46, contextIntervalMs)
    )
    private val attempts = mutableMapOf<VehicleSignal, Attempt>()

    fun dueSignals(catalog: Mode01Catalog, nowElapsedRealtimeMs: Long): Set<VehicleSignal> {
        require(nowElapsedRealtimeMs >= 0)
        return policies.filter { (signal, policy) ->
            catalog.support(policy.pid) == PidSupport.SUPPORTED && remainingMs(signal, nowElapsedRealtimeMs) == 0L
        }.keys.toCollection(linkedSetOf())
    }

    fun record(signal: VehicleSignal, completedAtElapsedRealtimeMs: Long, succeeded: Boolean) {
        require(completedAtElapsedRealtimeMs >= 0)
        val base = requireNotNull(policies[signal]) { "Only direct Mode 01 signals can be scheduled" }.intervalMs
        val previousInterval = attempts[signal]?.intervalMs ?: base
        val interval = if (succeeded) base else {
            // Saturate before multiplying, including caller-supplied Long-sized intervals.
            if (previousInterval > maximumFailureIntervalMs / 2) maximumFailureIntervalMs
            else (previousInterval * 2).coerceAtMost(maximumFailureIntervalMs)
        }
        attempts[signal] = Attempt(completedAtElapsedRealtimeMs, interval)
    }

    fun millisecondsUntilNext(catalog: Mode01Catalog, nowElapsedRealtimeMs: Long): Long {
        require(nowElapsedRealtimeMs >= 0)
        return policies.filterValues { catalog.support(it.pid) == PidSupport.SUPPORTED }.keys
            .minOfOrNull { remainingMs(it, nowElapsedRealtimeMs) } ?: contextIntervalMs
    }

    private fun remainingMs(signal: VehicleSignal, now: Long): Long {
        val previous = attempts[signal] ?: return 0
        if (now < previous.completedAtMs) return 0
        return (previous.intervalMs - (now - previous.completedAtMs)).coerceAtLeast(0)
    }
}
