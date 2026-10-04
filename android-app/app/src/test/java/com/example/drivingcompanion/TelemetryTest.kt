package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelemetryTest {
    private val signal = VehicleSignal.BOOST_BAR

    @Test fun `missing signal never becomes zero`() {
        val reading = TelemetrySnapshot().reading(signal, nowElapsedRealtimeMs = 1000L, maximumAgeMs = 500L)
        assertEquals(QualifiedReading.Unavailable(signal, ReadingUnavailableReason.NO_SAMPLE), reading)
        assertNull(HomeState.unavailable().gauges.first().displayValue)
    }

    @Test fun `stale data is not displayed as current`() {
        val measured = QualifiedReading.Measured(signal, 0.8, 100L, 1_000L, TelemetrySource.OBD)
        val snapshot = TelemetrySnapshot(mapOf(signal to measured))
        assertEquals(QualifiedReading.Stale(measured, 901L), snapshot.reading(signal, 1001L, 900L))
        val home = HomeState.fromTelemetry(snapshot, 1001L, 900L, Capability.Unavailable, Capability.Unavailable, MediaState(null, null))
        assertNull(home.gauges.first().displayValue)
        assertEquals("Leitura antiga", home.gauges.first().status)
    }

    @Test fun `clock reversal invalidates reading`() {
        val measured = QualifiedReading.Measured(signal, 0.8, 100L, 1_000L, TelemetrySource.OBD)
        val snapshot = TelemetrySnapshot(mapOf(signal to measured))
        assertEquals(QualifiedReading.Unavailable(signal, ReadingUnavailableReason.INVALID), snapshot.reading(signal, 99L, 100L))
    }

    @Test fun `nonfinite telemetry is rejected`() {
        try {
            QualifiedReading.Measured(signal, Double.NaN, 0L, 0L, TelemetrySource.OBD)
            throw AssertionError("Expected an invalid reading")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("finite"))
        }
    }
}
