package com.example.drivingcompanion

data class HomeGeometry(val wide: Boolean, val footerDp: Float, val gapDp: Float)

/** Reserve actual dial height before allocating the spectrum; never shrink gauges to a dot. */
object HomeSizing {
    fun readoutTypography(diameterDp: Float, characters: Int, fontScale: Float): DialTypography =
        DialSizing.typography(diameterDp * .88f, characters, fontScale)

    fun geometry(widthDp: Float, heightDp: Float): HomeGeometry {
        require(widthDp.isFinite() && widthDp > 0f)
        require(heightDp.isFinite() && heightDp > 0f)
        val wide = widthDp > heightDp
        return HomeGeometry(wide, minOf(if (wide) 108f else 132f, heightDp * if (wide) .46f else .24f),
            minOf(4f, heightDp / 60f))
    }
}

object GaugeScale {
    fun fraction(value: Double?, minimum: Double, maximum: Double): Float? {
        require(minimum.isFinite() && maximum.isFinite() && maximum > minimum)
        return value?.takeIf { it.isFinite() }?.let {
            ((it - minimum) / (maximum - minimum)).coerceIn(0.0, 1.0).toFloat()
        }
    }
}
