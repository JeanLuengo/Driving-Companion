package com.example.drivingcompanion

import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStateTest {
    @Test fun `real mode gauges never invent zero`() {
        HomeState.initial(demoMode = false).gauges.forEach { assertNull(it.displayValue) }
    }

    @Test fun `demo readings are visibly identified`() {
        HomeState.initial(demoMode = true).gauges.forEach {
            assertEquals("Simulado", it.status)
        }
    }

    @Test fun `real electrical gauge names its OBD voltage provenance`() {
        val voltage = QualifiedReading.Measured(
            VehicleSignal.BATTERY_VOLTAGE_V, 13.8, 100L, 200L, TelemetrySource.OBD
        )
        val home = HomeState.fromTelemetry(
            TelemetrySnapshot(mapOf(VehicleSignal.BATTERY_VOLTAGE_V to voltage)), 100L, 1_000L,
            Capability.Unavailable, Capability.Unavailable, MediaState(null, null)
        )
        assertEquals("13,8 V", home.gauges[2].displayValue?.replace('.', ','))
        assertEquals("Tensão ECU via OBD", home.gauges[2].status)
    }

    @Test fun `derived boost is explicitly identified`() {
        val boost = QualifiedReading.Measured(
            VehicleSignal.BOOST_BAR, .2, 100L, 200L, TelemetrySource.OBD_DERIVED
        )
        val home = HomeState.fromTelemetry(
            TelemetrySnapshot(mapOf(VehicleSignal.BOOST_BAR to boost)), 100L, 1_000L,
            Capability.Unavailable, Capability.Unavailable, MediaState(null, null)
        )
        assertEquals("Calculado via OBD", home.gauges[0].status)
    }

    @Test fun `navigation retains decided areas while home and music have separate mockup destinations`() {
        assertTrue(AppScreen.entries.containsAll(listOf(AppScreen.HOME, AppScreen.MUSIC, AppScreen.PERFORMANCE,
            AppScreen.ECONOMY, AppScreen.NAVIGATION, AppScreen.HEALTH, AppScreen.SETTINGS, AppScreen.MORE)))
        assertEquals("Home", AppScreen.HOME.label)
        assertEquals("Música", AppScreen.MUSIC.label)
    }
}
