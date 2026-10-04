package com.example.drivingcompanion

import org.junit.Assert.*
import org.junit.Test

class HomeLayoutTest {
    @Test fun reservesVisibleGaugesInShortLandscapeAndPortrait() {
        listOf(800f to 220f, 640f to 180f, 360f to 540f, 412f to 700f).forEach { (w, h) ->
            val g = HomeSizing.geometry(w, h)
            assertEquals(w > h, g.wide)
            assertTrue(g.footerDp >= 80f)
            assertTrue(g.footerDp < h * .5f)
            assertTrue(g.gapDp in 0f..4f)
        }
    }
    @Test fun rejectsInvalidViewports() {
        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertThrows(IllegalArgumentException::class.java) { HomeSizing.geometry(it, 200f) }
            assertThrows(IllegalArgumentException::class.java) { HomeSizing.geometry(800f, it) }
        }
    }
    @Test fun readoutsReserveWidthForNegativeBoostAndLargerFonts() {
        listOf(60f, 80f, 103f, 132f).forEach { diameter ->
            listOf(1f, 1.3f, 2f).forEach { fontScale ->
                listOf("0", "14,7", "-0,70", "150").forEach { value ->
                    val typography = HomeSizing.readoutTypography(diameter, value.length, fontScale)
                    val estimatedGlyphWidth = typography.valueSp * fontScale * .70f * value.length
                    assertTrue("$value at diameter=$diameter fontScale=$fontScale", estimatedGlyphWidth <= diameter * .56f)
                }
            }
        }
    }
    @Test fun boostScalePreservesVacuumZeroAndPositivePressure() {
        assertEquals(0f, GaugeScale.fraction(-1.0, -1.0, 2.0)!!, .0001f)
        assertEquals(1f / 3f, GaugeScale.fraction(0.0, -1.0, 2.0)!!, .0001f)
        assertEquals(.5f, GaugeScale.fraction(.5, -1.0, 2.0)!!, .0001f)
        assertEquals(1f, GaugeScale.fraction(2.0, -1.0, 2.0)!!, .0001f)
    }
    @Test fun invalidOrMissingReadingHasNoNeedleAndBoundsOnlyClampPresentation() {
        listOf(null, Double.NaN, Double.POSITIVE_INFINITY).forEach { assertNull(GaugeScale.fraction(it, -1.0, 2.0)) }
        assertEquals(0f, GaugeScale.fraction(-5.0, -1.0, 2.0)!!, 0f)
        assertEquals(1f, GaugeScale.fraction(5.0, -1.0, 2.0)!!, 0f)
        assertThrows(IllegalArgumentException::class.java) { GaugeScale.fraction(1.0, 2.0, 2.0) }
    }
}
