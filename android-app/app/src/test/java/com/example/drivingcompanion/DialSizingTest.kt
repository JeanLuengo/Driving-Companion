package com.example.drivingcompanion

import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class DialSizingTest {
    private val diameters = listOf(48f, 80f, 110f, 145f, 185f, 300f)
    private val characterCounts = listOf(1, 3, 5, 8)
    private val fontScales = listOf(1f, 1.5f, 2f)

    @Test
    fun typographyValuesArePositiveAndFiniteAcrossRequestedInputs() {
        for (diameter in diameters) {
            for (characters in characterCounts) {
                for (fontScale in fontScales) {
                    val typography = DialSizing.typography(diameter, characters, fontScale)

                    assertTrue(typography.valueSp.isFinite() && typography.valueSp > 0f)
                    assertTrue(typography.unitSp.isFinite() && typography.unitSp > 0f)
                    assertTrue(typography.auxiliarySp.isFinite() && typography.auxiliarySp > 0f)
                    assertTrue("valueSp exceeded 28 for d=$diameter", typography.valueSp <= 28f)
                    assertTrue("unitSp exceeded 10 for d=$diameter", typography.unitSp <= 10f)
                    assertTrue("auxiliarySp exceeded 9 for d=$diameter", typography.auxiliarySp <= 9f)
                }
            }
        }
    }

    @Test
    fun valueTextFitsAvailableDialWidthWhenOneSpFloorDoesNotInterfere() {
        for (diameter in diameters) {
            for (characters in characterCounts) {
                for (fontScale in fontScales) {
                    val typography = DialSizing.typography(diameter, characters, fontScale)
                    val unconstrainedWidthSize = (diameter / fontScale) * .52f / (characters * .62f)
                    if (unconstrainedWidthSize >= 1f) {
                        val estimatedTextWidth = typography.valueSp * fontScale * characters * .62f
                        assertTrue(
                            "text did not fit for d=$diameter, chars=$characters, scale=$fontScale: $estimatedTextWidth",
                            estimatedTextWidth <= diameter * .52f + 0.001f
                        )
                    }
                }
            }
        }
    }

    @Test
    fun smallerDialsAndLongerTextReduceValueFontSize() {
        val acrossDiameters = diameters.map { DialSizing.typography(it, characterCount = 3).valueSp }
        // The 28sp cap deliberately creates plateaus at larger diameters.
        assertTrue(acrossDiameters.zipWithNext().all { (smaller, larger) -> smaller <= larger })
        assertTrue(acrossDiameters.first() < acrossDiameters.last())

        val acrossLengths = characterCounts.map { DialSizing.typography(185f, it).valueSp }
        assertTrue(acrossLengths.zipWithNext().all { (shorter, longer) -> shorter >= longer })
        assertTrue(acrossLengths.first() > acrossLengths.last())
    }

    @Test
    fun increasingFontScalePreservesFitWhereMinimumSizeDoesNotInterfere() {
        for (diameter in diameters) {
            for (characters in characterCounts) {
                for (fontScale in fontScales) {
                    val typography = DialSizing.typography(diameter, characters, fontScale)
                    val unconstrainedWidthSize = (diameter / fontScale) * .52f / (characters * .62f)
                    if (unconstrainedWidthSize >= 1f) {
                        val estimatedTextWidth = typography.valueSp * fontScale * characters * .62f
                        assertTrue(estimatedTextWidth <= diameter * .52f + 0.001f)
                    }
                }
            }
        }
    }

    @Test
    fun rejectsInvalidDiameterCharacterCountAndFontScale() {
        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { diameter ->
            assertThrows(IllegalArgumentException::class.java) {
                DialSizing.typography(diameter, characterCount = 1)
            }
        }
        listOf(0, -1).forEach { characters ->
            assertThrows(IllegalArgumentException::class.java) {
                DialSizing.typography(diameterDp = 100f, characterCount = characters)
            }
        }
        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { fontScale ->
            assertThrows(IllegalArgumentException::class.java) {
                DialSizing.typography(diameterDp = 100f, characterCount = 1, fontScale = fontScale)
            }
        }
    }
}
