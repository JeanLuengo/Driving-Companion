package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdPollingScheduleTest {
    private val catalog = Mode01Catalog(
        mapOf(
            0 to setOf(0x0B, 0x0C, 0x05, 0x20),
            0x20 to setOf(0x33, 0x40),
            0x40 to setOf(0x42, 0x5C)
        )
    )

    private val essentialSignals = setOf(
        VehicleSignal.MAP_KPA,
        VehicleSignal.RPM,
        VehicleSignal.BATTERY_VOLTAGE_V
    )
    private val contextSignals = setOf(
        VehicleSignal.BAROMETRIC_PRESSURE_KPA,
        VehicleSignal.OIL_TEMPERATURE_C,
        VehicleSignal.COOLANT_TEMPERATURE_C
    )

    @Test
    fun firstReadMakesEverySupportedSignalDue() {
        val schedule = ObdPollingSchedule()

        assertEquals(essentialSignals + contextSignals, schedule.dueSignals(catalog, 0))
        assertEquals(0L, schedule.millisecondsUntilNext(catalog, 0))
    }

    @Test
    fun essentialAndContextSignalsFollowTheirOwnCadences() {
        val schedule = ObdPollingSchedule()
        val first = schedule.dueSignals(catalog, 0)
        first.forEach { schedule.record(it, completedAtElapsedRealtimeMs = 0, succeeded = true) }

        assertEquals(emptySet<VehicleSignal>(), schedule.dueSignals(catalog, 999))
        assertEquals(essentialSignals, schedule.dueSignals(catalog, 1_000))
        assertEquals(1_000L, schedule.millisecondsUntilNext(catalog, 0))
        essentialSignals.forEach { schedule.record(it, completedAtElapsedRealtimeMs = 2_000, succeeded = true) }
        assertEquals(contextSignals, schedule.dueSignals(catalog, 2_500))
    }

    @Test
    fun onlySupportedSignalsAreScheduledAndUnknownCatalogUsesContextInterval() {
        val schedule = ObdPollingSchedule()
        val partialCatalog = Mode01Catalog(mapOf(0 to setOf(0x0B, 0x20)))

        assertEquals(setOf(VehicleSignal.MAP_KPA), schedule.dueSignals(partialCatalog, 0))
        assertEquals(2_500L, schedule.millisecondsUntilNext(Mode01Catalog(emptyMap()), 0))
        assertEquals(emptySet<VehicleSignal>(), schedule.dueSignals(Mode01Catalog(emptyMap()), 0))
    }

    @Test
    fun failuresBackOffToMaximumAndSuccessResetsBaseCadence() {
        val schedule = ObdPollingSchedule(
            essentialIntervalMs = 1_000,
            contextIntervalMs = 2_500,
            maximumFailureIntervalMs = 4_000
        )
        val signal = VehicleSignal.MAP_KPA

        schedule.dueSignals(catalog, 0)
        schedule.record(signal, completedAtElapsedRealtimeMs = 0, succeeded = false)
        assertTrue(signal !in schedule.dueSignals(catalog, 1_999))
        assertTrue(signal in schedule.dueSignals(catalog, 2_000))

        schedule.record(signal, completedAtElapsedRealtimeMs = 2_000, succeeded = false)
        assertTrue(signal in schedule.dueSignals(catalog, 6_000))
        schedule.record(signal, completedAtElapsedRealtimeMs = 6_000, succeeded = false)
        assertTrue(signal !in schedule.dueSignals(catalog, 9_999))
        assertTrue(signal in schedule.dueSignals(catalog, 10_000))

        schedule.record(signal, completedAtElapsedRealtimeMs = 10_000, succeeded = true)
        assertTrue(signal !in schedule.dueSignals(catalog, 10_999))
        assertTrue(signal in schedule.dueSignals(catalog, 11_000))
    }

    @Test
    fun decreasingClockMakesPreviouslyScheduledReadsDueImmediately() {
        val schedule = ObdPollingSchedule()
        schedule.dueSignals(catalog, 5_000).forEach {
            schedule.record(it, completedAtElapsedRealtimeMs = 5_000, succeeded = true)
        }

        assertEquals(essentialSignals + contextSignals, schedule.dueSignals(catalog, 4_999))
        assertEquals(0L, schedule.millisecondsUntilNext(catalog, 4_999))
    }

    @Test
    fun failureIntervalsSaturateWithoutLongOverflow() {
        val schedule = ObdPollingSchedule(Long.MAX_VALUE / 2 + 1, Long.MAX_VALUE, Long.MAX_VALUE)
        val mapOnly = Mode01Catalog(mapOf(0 to setOf(0x0B)))
        repeat(10) { schedule.record(VehicleSignal.MAP_KPA, 0, succeeded = false) }
        assertEquals(Long.MAX_VALUE, schedule.millisecondsUntilNext(mapOnly, 0))
        assertTrue(schedule.dueSignals(mapOnly, Long.MAX_VALUE).contains(VehicleSignal.MAP_KPA))
    }

    @Test
    fun validatesIntervalsAndRejectsNegativeTimestamps() {
        assertThrows(IllegalArgumentException::class.java) {
            ObdPollingSchedule(essentialIntervalMs = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ObdPollingSchedule(essentialIntervalMs = 3_000, contextIntervalMs = 2_500)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ObdPollingSchedule(contextIntervalMs = 16_000, maximumFailureIntervalMs = 15_000)
        }

        val schedule = ObdPollingSchedule()
        assertThrows(IllegalArgumentException::class.java) { schedule.dueSignals(catalog, -1) }
        assertThrows(IllegalArgumentException::class.java) { schedule.millisecondsUntilNext(catalog, -1) }
        assertThrows(IllegalArgumentException::class.java) {
            schedule.record(VehicleSignal.MAP_KPA, completedAtElapsedRealtimeMs = -1, succeeded = true)
        }
    }
}
