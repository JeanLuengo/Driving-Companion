package com.example.drivingcompanion

enum class ClusterLayout(val id: String, val label: String) {
    CENTRAL("central", "Central"),
    FIVE_DIALS("five_dials", "5 círculos");

    fun next(): ClusterLayout = if (this == CENTRAL) FIVE_DIALS else CENTRAL

    companion object {
        fun fromId(id: String?): ClusterLayout = entries.firstOrNull { it.id == id } ?: CENTRAL
    }
}

data class ClusterGeometry(
    val wide: Boolean,
    val motorDp: Float,
    val secondaryDp: Float,
    val outerDp: Float,
    val panelWidthDp: Float,
    val panelHeightDp: Float,
    val captionDp: Float,
    val gapDp: Float,
    val widthDp: Float,
    val heightDp: Float
)

/** Size the complete cluster first; never distribute individual dials across unused width. */
object ClusterSizing {
    fun geometry(widthDp: Float, heightDp: Float, layout: ClusterLayout): ClusterGeometry {
        require(widthDp.isFinite() && widthDp > 0f)
        require(heightDp.isFinite() && heightDp > 0f)
        val wide = widthDp > heightDp
        val caption = minOf(28f, heightDp / 8f, widthDp / 12f)
        val gap = minOf(4f, widthDp / 40f, heightDp / 80f)
        val motor: Float
        val secondary: Float
        val outer: Float
        val panelWidth: Float
        val panelHeight: Float
        val width: Float
        val height: Float
        if (layout == ClusterLayout.CENTRAL) {
            motor = if (wide) minOf((widthDp - gap * 2f) / 2.28f, heightDp - caption)
                else minOf(widthDp * .78f, (heightDp - caption * 2f - gap) / 2f)
            panelWidth = if (wide) motor * .64f else (widthDp - gap) / 2f
            panelHeight = motor + caption
            val padding = caption / 7f
            val smallCaption = caption * (24f / 28f)
            secondary = minOf(panelWidth - padding * 2f,
                (panelHeight - padding * 2f - smallCaption * 2f - gap) / 2f)
            outer = secondary
            width = if (wide) motor + panelWidth * 2f + gap * 2f else widthDp
            height = if (wide) panelHeight else motor + caption + panelHeight + gap
        } else {
            motor = if (wide) minOf((widthDp - gap * 4f) / 3.9f, heightDp - caption)
                else minOf((widthDp - gap) / 1.44f, (heightDp - caption * 3f - gap * 2f) / 2.44f)
            secondary = motor * if (wide) .85f else .72f
            outer = motor * if (wide) .60f else .72f
            panelWidth = 0f
            panelHeight = 0f
            width = if (wide) motor + secondary * 2f + outer * 2f + gap * 4f else secondary * 2f + gap
            height = if (wide) motor + caption else motor + secondary * 2f + caption * 3f + gap * 2f
        }
        return ClusterGeometry(wide, motor, secondary, outer, panelWidth, panelHeight,
            caption, gap, width, height)
    }
}
