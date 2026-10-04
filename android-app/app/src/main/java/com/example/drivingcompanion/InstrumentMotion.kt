package com.example.drivingcompanion

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import java.util.Locale

/** Presentation only: interpolation never enters telemetry, diagnostics or domain calculations. */
internal object InstrumentMotion {
    val spec: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 220f, visibilityThreshold = 0.01f)
    private val locale = Locale.forLanguageTag("pt-BR")

    fun target(reading: InstrumentReading): Float? = reading.value?.takeIf { it.isFinite() }
        ?.toFloat()?.takeIf { it.isFinite() }

    fun display(reading: InstrumentReading, interpolated: Float): InstrumentReading {
        if (reading.value == null) return reading
        val target = target(reading) ?: return reading.copy(value = null, displayValue = null, status = "Leitura inválida")
        var value = if (interpolated.isFinite()) interpolated.toDouble() else target.toDouble()
        // The display's inertia must not invent negative RPM/speed/fuel on rapid reversals to zero.
        if (reading.unit in listOf("rpm", "km/h", "%")) value = value.coerceAtLeast(0.0)
        if (reading.unit == "%") value = value.coerceAtMost(100.0)
        val decimals = when {
            reading.unit == "bar" -> 2
            reading.unit == "V" || reading.label == "AMBIENTE" -> 1
            else -> 0
        }
        return reading.copy(value = value, displayValue = String.format(locale, "%.${decimals}f %s", value, reading.unit))
    }
}

@Composable
internal fun animatedInstrumentReading(reading: InstrumentReading): InstrumentReading {
    val target = InstrumentMotion.target(reading)
    // Removing the animation group cancels it immediately. Recovery starts at the first valid
    // sample, rather than sweeping through made-up values from an old/disconnected reading.
    if (target == null) return InstrumentMotion.display(reading, 0f)
    return key(reading.label, reading.unit) {
        val value by animateFloatAsState(target, InstrumentMotion.spec,
            label = "instrument-${reading.label}")
        InstrumentMotion.display(reading, value)
    }
}
