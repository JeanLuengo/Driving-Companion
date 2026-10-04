package com.example.drivingcompanion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ClusterLayoutTest {
    private val viewports = listOf(
        320f to 480f,
        360f to 640f,
        412f to 700f,
        640f to 180f,
        800f to 220f,
        1000f to 350f,
        400f to 400f
    )

    @Test
    fun layoutIdsAreStableAndUnknownOrNullIdsUseCentral() {
        assertEquals("central", ClusterLayout.CENTRAL.id)
        assertEquals("five_dials", ClusterLayout.FIVE_DIALS.id)
        assertEquals(ClusterLayout.CENTRAL, ClusterLayout.fromId("central"))
        assertEquals(ClusterLayout.FIVE_DIALS, ClusterLayout.fromId("five_dials"))
        listOf(null, "", "CENTRAL", "five-dial", "unknown").forEach { id ->
            assertEquals(ClusterLayout.CENTRAL, ClusterLayout.fromId(id))
        }
    }

    @Test
    fun layoutsAlternateInBothDirections() {
        assertEquals(ClusterLayout.FIVE_DIALS, ClusterLayout.CENTRAL.next())
        assertEquals(ClusterLayout.CENTRAL, ClusterLayout.FIVE_DIALS.next())
        assertEquals(ClusterLayout.CENTRAL, ClusterLayout.CENTRAL.next().next())
        assertEquals(ClusterLayout.FIVE_DIALS, ClusterLayout.FIVE_DIALS.next().next())
    }

    @Test
    fun realisticViewportsProduceFinitePositiveFittingGeometry() {
        for ((width, height) in viewports) {
            for (layout in ClusterLayout.entries) {
                val geometry = ClusterSizing.geometry(width, height, layout)
                val context = "${layout.id} at ${width}x$height"
                val diameters = listOf(geometry.motorDp, geometry.secondaryDp, geometry.outerDp)

                assertEquals(context, width > height, geometry.wide)
                assertTrue("$context: gap=${geometry.gapDp}", geometry.gapDp in 0f..4f)
                diameters.forEach { diameter ->
                    assertTrue("$context: invalid diameter $diameter", diameter.isFinite() && diameter > 0f)
                }
                assertTrue("$context: motor must exceed secondary", geometry.motorDp > geometry.secondaryDp)
                assertTrue("$context: width=${geometry.widthDp}",
                    geometry.widthDp.isFinite() && geometry.widthDp > 0f && geometry.widthDp <= width + 0.02f)
                assertTrue("$context: height=${geometry.heightDp}",
                    geometry.heightDp.isFinite() && geometry.heightDp > 0f && geometry.heightDp <= height + 0.02f)
                if (layout == ClusterLayout.CENTRAL) {
                    assertTrue("$context: panel width=${geometry.panelWidthDp}", geometry.panelWidthDp.isFinite() && geometry.panelWidthDp > 0f)
                    assertTrue("$context: panel height=${geometry.panelHeightDp}", geometry.panelHeightDp.isFinite() && geometry.panelHeightDp > 0f)
                }
            }
        }
    }

    @Test
    fun squareViewportIsNotClassifiedAsWide() {
        for (layout in ClusterLayout.entries) {
            assertEquals(false, ClusterSizing.geometry(400f, 400f, layout).wide)
        }
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteDimensions() {
        val invalidDimensions = listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)
        for (invalid in invalidDimensions) {
            assertThrows(IllegalArgumentException::class.java) {
                ClusterSizing.geometry(invalid, 400f, ClusterLayout.CENTRAL)
            }
            assertThrows(IllegalArgumentException::class.java) {
                ClusterSizing.geometry(400f, invalid, ClusterLayout.FIVE_DIALS)
            }
        }
    }
}
