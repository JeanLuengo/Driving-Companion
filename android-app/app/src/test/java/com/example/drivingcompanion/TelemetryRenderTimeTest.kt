package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TelemetryRenderTimeTest {
    private val snapshot = TelemetrySnapshot(mapOf(
        VehicleSignal.RPM to QualifiedReading.Measured(VehicleSignal.RPM, 0.0, 1_050, 2_000, TelemetrySource.OBD),
        VehicleSignal.SPEED_KMH to QualifiedReading.Measured(VehicleSignal.SPEED_KMH, 41.0, 1_050, 2_000, TelemetrySource.OBD)
    ))

    @Test fun freshEmissionBetweenTimerTicksRemainsMeasured() {
        val oldRendering = PerformanceState.fromTelemetry(snapshot, 1_000, 5_000)
        assertEquals("Leitura inválida", oldRendering.rpm.status)
        val now = TelemetryRenderTime.current(lastUiTickMs = 1_000, currentMonotonicMs = 1_100)
        val corrected = PerformanceState.fromTelemetry(snapshot, now, 5_000)
        assertEquals("Via OBD", corrected.rpm.status)
        assertEquals("0 rpm", corrected.rpm.displayValue)
        assertEquals("41 km/h", corrected.speed.displayValue)
    }

    @Test fun frozenTelemetryStillAgesOutOnTimerUpdates() {
        val now = TelemetryRenderTime.current(lastUiTickMs = 6_100, currentMonotonicMs = 6_101)
        val state = PerformanceState.fromTelemetry(snapshot, now, 5_000)
        assertEquals("Leitura antiga", state.rpm.status)
        assertNull(state.rpm.value)
    }

    @Test fun trulyFutureSampleIsStillRejected() {
        val future = TelemetrySnapshot(mapOf(VehicleSignal.RPM to
            QualifiedReading.Measured(VehicleSignal.RPM, 2_000.0, 1_200, 2_000, TelemetrySource.OBD)))
        val now = TelemetryRenderTime.current(1_000, 1_100)
        val state = PerformanceState.fromTelemetry(future, now, 5_000)
        assertEquals("Leitura inválida", state.rpm.status)
        assertNull(state.rpm.value)
    }

    @Test fun renderClockDoesNotRegressAndRejectsNegativeInputs() {
        assertEquals(1_000L, TelemetryRenderTime.current(1_000, 999))
        assertThrows(IllegalArgumentException::class.java) { TelemetryRenderTime.current(-1, 1_000) }
        assertThrows(IllegalArgumentException::class.java) { TelemetryRenderTime.current(1_000, -1) }
    }
}
