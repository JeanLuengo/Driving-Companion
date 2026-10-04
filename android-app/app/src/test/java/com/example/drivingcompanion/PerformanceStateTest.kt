package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceStateTest {
    private fun measured(signal: VehicleSignal, value: Double, source: TelemetrySource = TelemetrySource.OBD) =
        QualifiedReading.Measured(signal, value, 100L, 1_000L, source)

    @Test fun `missing readings remain unavailable and unsupported reason is clear`() {
        val empty = PerformanceState.fromTelemetry(TelemetrySnapshot(), 100L, 1_000L)
        assertNull(empty.speed.value)
        assertNull(empty.speed.displayValue)
        assertEquals("Sem leitura", empty.speed.status)

        val snapshot = TelemetrySnapshot(mapOf(
            VehicleSignal.BOOST_BAR to QualifiedReading.Unavailable(VehicleSignal.BOOST_BAR, ReadingUnavailableReason.UNSUPPORTED)
        ))
        val state = PerformanceState.fromTelemetry(snapshot, 100L, 1_000L)
        assertNull(state.boost.value)
        assertNull(state.boost.displayValue)
        assertEquals("Não suportado", state.boost.status)
    }

    @Test fun `stale readings use snapshot age validation and are hidden`() {
        val snapshot = TelemetrySnapshot(mapOf(VehicleSignal.RPM to measured(VehicleSignal.RPM, 1200.0)))
        val rpm = PerformanceState.fromTelemetry(snapshot, 1_101L, 1_000L).rpm
        assertNull(rpm.value)
        assertNull(rpm.displayValue)
        assertEquals("Leitura antiga", rpm.status)
    }

    @Test fun `measured zero is shown and values use requested precision`() {
        val snapshot = TelemetrySnapshot(mapOf(
            VehicleSignal.SPEED_KMH to measured(VehicleSignal.SPEED_KMH, 0.0),
            VehicleSignal.BOOST_BAR to measured(VehicleSignal.BOOST_BAR, 0.426),
            VehicleSignal.BATTERY_VOLTAGE_V to measured(VehicleSignal.BATTERY_VOLTAGE_V, 13.84),
            VehicleSignal.AMBIENT_TEMPERATURE_C to measured(VehicleSignal.AMBIENT_TEMPERATURE_C, 21.25)
        ))
        val state = PerformanceState.fromTelemetry(snapshot, 100L, 0L)
        assertEquals(0.0, state.speed.value!!, 0.0)
        assertEquals("0 km/h", state.speed.displayValue)
        assertEquals("0,43 bar", state.boost.displayValue)
        assertEquals("13,8 V", state.battery.displayValue)
        assertEquals("21,3 °C", state.ambient.displayValue)
    }

    @Test fun `preview is wholly demo and never claims real telemetry provenance`() {
        val state = PerformanceState.preview()
        listOf(state.speed, state.rpm, state.boost, state.oil, state.coolant, state.battery, state.fuel, state.ambient)
            .forEach {
                assertEquals("Simulado", it.status)
                assertTrue(it.value != null)
                assertTrue(it.displayValue != null)
            }
        assertEquals(0.0, state.speed.value!!, 0.0)
        assertEquals("0 km/h", state.speed.displayValue)
    }

    @Test fun `source provenance distinguishes obd and derived values`() {
        val snapshot = TelemetrySnapshot(mapOf(
            VehicleSignal.RPM to measured(VehicleSignal.RPM, 2000.0, TelemetrySource.OBD),
            VehicleSignal.BOOST_BAR to measured(VehicleSignal.BOOST_BAR, 0.35, TelemetrySource.OBD_DERIVED),
            VehicleSignal.FUEL_LEVEL_PERCENT to measured(VehicleSignal.FUEL_LEVEL_PERCENT, 0.0, TelemetrySource.DEMO)
        ))
        val state = PerformanceState.fromTelemetry(snapshot, 100L, 0L)
        assertEquals("Via OBD", state.rpm.status)
        assertEquals("Calculado via OBD", state.boost.status)
        assertEquals("Simulado", state.fuel.status)
        assertEquals("0 %", state.fuel.displayValue)
    }
}
