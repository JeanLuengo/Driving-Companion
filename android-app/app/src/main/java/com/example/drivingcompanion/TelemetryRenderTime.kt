package com.example.drivingcompanion

/** A timer invalidates the UI for aging; it must not timestamp a newer telemetry emission. */
object TelemetryRenderTime {
    fun current(lastUiTickMs: Long, currentMonotonicMs: Long): Long {
        require(lastUiTickMs >= 0 && currentMonotonicMs >= 0)
        return maxOf(lastUiTickMs, currentMonotonicMs)
    }
}
