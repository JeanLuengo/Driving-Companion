package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Test

class MonitoringCoverageTest {
    private fun reading(value: Double?, display: String?) = InstrumentReading(
        label = "TESTE", value = value, displayValue = display, status = "Leitura antiga", unit = ""
    )

    @Test fun zeroWithDisplayValueCountsAsAvailable() {
        assertEquals(1, MonitoringCoverage.count(listOf(reading(0.0, "0 km/h"))))
    }

    @Test fun nullAndStaleReadingsDoNotCount() {
        assertEquals(0, MonitoringCoverage.count(listOf(reading(null, null))))
    }

    @Test fun nonFiniteValuesDoNotCountEvenWithDisplayText() {
        assertEquals(0, MonitoringCoverage.count(listOf(reading(Double.NaN, "NaN"), reading(Double.POSITIVE_INFINITY, "∞"))))
    }

    @Test fun emptyListHasNoAvailableReadings() {
        assertEquals(0, MonitoringCoverage.count(emptyList()))
    }
}
