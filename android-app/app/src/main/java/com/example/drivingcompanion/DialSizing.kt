package com.example.drivingcompanion

/** Numeric glyphs are sized from available dial geometry, not the device's screen width. */
data class DialTypography(val valueSp: Float, val unitSp: Float, val auxiliarySp: Float)

object DialSizing {
    fun typography(diameterDp: Float, characterCount: Int, fontScale: Float = 1f): DialTypography {
        require(diameterDp.isFinite() && diameterDp > 0f)
        require(characterCount > 0)
        require(fontScale.isFinite() && fontScale > 0f)
        val usable = diameterDp / fontScale
        val widthLimit = usable * .52f / (characterCount * .62f)
        return DialTypography(
            valueSp = minOf(usable * .17f, widthLimit, 28f).coerceAtLeast(1f),
            unitSp = minOf(usable * .075f, 10f).coerceAtLeast(1f),
            auxiliarySp = minOf(usable * .065f, 9f).coerceAtLeast(1f)
        )
    }
}
