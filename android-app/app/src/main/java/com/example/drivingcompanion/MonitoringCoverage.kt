package com.example.drivingcompanion

/** Counts usable displayed measurements; this is data coverage, not a health or efficiency score. */
internal object MonitoringCoverage {
    fun count(readings: List<InstrumentReading>): Int = readings.count { reading ->
        reading.value?.isFinite() == true && reading.displayValue != null
    }
}
