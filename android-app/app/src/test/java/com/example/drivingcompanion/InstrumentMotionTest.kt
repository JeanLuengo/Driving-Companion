package com.example.drivingcompanion

import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.VectorConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM policy and animation math checks; not screenshot/E2E or whole-app stability coverage. */
class InstrumentMotionTest {
    private fun reading(value: Double?, unit: String, label: String = unit) =
        InstrumentReading(label, value, value?.toString(), "Via OBD", unit)

    private fun animation(target: Float, initial: Float, velocity: Float = 0f) =
        TargetBasedAnimation(
            animationSpec = InstrumentMotion.spec,
            typeConverter = Float.VectorConverter,
            initialValue = initial,
            targetValue = target,
            initialVelocityVector = AnimationVector1D(velocity)
        )

    private fun valueAt(animation: TargetBasedAnimation<Float, AnimationVector1D>, nanos: Long) =
        animation.getValueFromNanos(nanos)

    private fun velocityAt(animation: TargetBasedAnimation<Float, AnimationVector1D>, nanos: Long) =
        animation.getVelocityVectorFromNanos(nanos).value

    @Test fun `spring starts exactly at initial and progresses monotonically without overshoot`() {
        for ((start, end) in listOf(0f to 100f, 5_000f to 0f)) {
            val anim = animation(end, start)
            assertEquals(start, valueAt(anim, 0L), 0f)
            val mid = valueAt(anim, 160_000_000L)
            assertTrue("a frame must be strictly between samples, not a teleport", mid > minOf(start, end) && mid < maxOf(start, end))
            var previous = start
            for (millis in 16L..3_000L step 16L) {
                val value = valueAt(anim, millis * 1_000_000L)
                assertTrue("motion must be monotonic at $millis ms", if (end >= start) value >= previous else value <= previous)
                assertTrue("motion must not cross target at $millis ms", if (end >= start) value <= end else value >= end)
                previous = value
            }
            assertEquals(end, valueAt(anim, anim.durationNanos + 1L), 0f)
        }
    }

    @Test fun `retarget at sampled frame preserves current position and velocity`() {
        val first = animation(100f, 0f)
        val frameNanos = 160_000_000L
        val current = valueAt(first, frameNanos)
        val velocity = velocityAt(first, frameNanos)
        val retargeted = animation(35f, current, velocity)

        assertEquals(current, valueAt(retargeted, 0L), 0f)
        assertEquals(velocity, velocityAt(retargeted, 0L), 0.001f)
    }

    @Test fun `invalid targets are rejected including values beyond float range`() {
        assertNull(InstrumentMotion.target(reading(Double.NaN, "rpm")))
        assertNull(InstrumentMotion.target(reading(Double.POSITIVE_INFINITY, "rpm")))
        assertNull(InstrumentMotion.target(reading(Double.NEGATIVE_INFINITY, "rpm")))
        assertNull(InstrumentMotion.target(reading(Double.MAX_VALUE, "rpm")))
        assertEquals(4f, InstrumentMotion.target(reading(4.0, "rpm")))
    }

    @Test fun `absent input remains absent and invalid input is hidden immediately`() {
        val absent = reading(null, "km/h")
        assertSame(absent, InstrumentMotion.display(absent, 42f))
        val invalid = reading(Double.NaN, "rpm")
        val hidden = InstrumentMotion.display(invalid, 42f)
        assertNull(hidden.value)
        assertNull(hidden.displayValue)
        assertEquals("Leitura inválida", hidden.status)
    }

    @Test fun `display uses pt-BR precision and numeric value matches formatted decimal`() {
        data class Case(val source: InstrumentReading, val interpolated: Float, val text: String)
        val cases = listOf(
            Case(reading(0.126, "bar", "BOOST"), 0.126f, "0,13 bar"),
            Case(reading(13.84, "V", "BATERIA"), 13.84f, "13,8 V"),
            Case(reading(21.25, "°C", "AMBIENTE"), 21.25f, "21,3 °C"),
            Case(reading(53.7, "km/h"), 53.7f, "54 km/h"),
            Case(reading(1234.6, "rpm"), 1234.6f, "1235 rpm")
        )
        cases.forEach { (source, interpolated, expectedText) ->
            val shown = InstrumentMotion.display(source, interpolated)
            assertEquals(expectedText, shown.displayValue)
            // Keep the needle continuous; only its accompanying text is rounded to display precision.
            assertEquals(interpolated.toDouble(), shown.value!!, 0.0)
            assertEquals("Via OBD", shown.status)
        }
    }

    @Test fun `display transformation does not mutate telemetry reading`() {
        val source = reading(12.345, "bar", "BOOST")
        val before = source.copy()
        val shown = InstrumentMotion.display(source, 9.876f)
        assertEquals(before, source)
        assertEquals(9.876f.toDouble(), shown.value!!, 0.000001)
        assertEquals("9,88 bar", shown.displayValue)
        assertEquals("12.345", source.displayValue)
    }

    @Test fun `negative boost vacuum is preserved rather than clamped to zero`() {
        val shown = InstrumentMotion.display(reading(-0.4, "bar", "BOOST"), -0.4f)
        assertEquals(-0.4f.toDouble(), shown.value!!, 0.0)
        assertEquals("-0,40 bar", shown.displayValue)
    }

    @Test fun `RPM speed and percentage display inertia cannot go negative and fuel caps at one hundred`() {
        listOf("rpm", "km/h", "%").forEach { unit ->
            val shown = InstrumentMotion.display(reading(10.0, unit), -3.5f)
            assertEquals(0.0, shown.value!!, 0.0)
            assertEquals("0 $unit", shown.displayValue)
        }
        val capped = InstrumentMotion.display(reading(80.0, "%"), 125.0f)
        assertEquals(100.0, capped.value!!, 0.0)
        assertEquals("100 %", capped.displayValue)
    }
}
