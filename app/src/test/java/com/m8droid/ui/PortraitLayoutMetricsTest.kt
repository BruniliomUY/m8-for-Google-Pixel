package com.m8droid.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PortraitLayoutMetricsTest {
    private val tolerance = 0.01f

    // Pixel 7 Pro is 411 x 891 dp at both QHD+ and FHD+. The worst case for the
    // body is three-button navigation: 891 - 52 status - 44 header - 48 nav.
    private val pixelWidth = 411f
    private val pixelGestureNav = 771f
    private val pixelButtonNav = 747f

    @Test
    fun `pixel 7 pro display uses the full width`() {
        listOf(pixelGestureNav, pixelButtonNav).forEach { height ->
            val metrics = PortraitLayoutMetrics.compute(pixelWidth, height)
            assertEquals(pixelWidth, metrics.displayWidth, tolerance)
            assertEquals(pixelWidth * 0.75f, metrics.displayHeight, tolerance)
        }
    }

    @Test
    fun `pixel 7 pro quick actions cover neither the display nor the keys`() {
        listOf(pixelGestureNav, pixelButtonNav).forEach { height ->
            val metrics = PortraitLayoutMetrics.compute(pixelWidth, height)
            val displayBottom = metrics.modifierBarHeight + metrics.displayHeight
            val controlsTop = height - metrics.controlsHeight
            assertTrue(metrics.quickActionTop >= displayBottom - tolerance)
            assertTrue(
                metrics.quickActionTop + PortraitLayoutMetrics.QUICK_ACTION_HEIGHT <= controlsTop + tolerance,
            )
            assertTrue(metrics.controlsHeight >= PortraitLayoutMetrics.COMFORTABLE_CONTROLS_HEIGHT)
        }
    }

    @Test
    fun `sections always add up to the available height and keep the aspect ratio`() {
        val sizes = listOf(320f to 420f, 360f to 524f, 411f to 771f, 600f to 850f, 800f to 1100f, 411f to 200f)
        sizes.forEach { (width, height) ->
            val metrics = PortraitLayoutMetrics.compute(width, height)
            val total = metrics.modifierBarHeight + metrics.displayHeight +
                metrics.quickActionStripHeight + metrics.controlsHeight
            assertEquals(height, total, tolerance, "total for $width x $height")
            assertTrue(metrics.displayWidth <= width + tolerance, "width for $width x $height")
            assertEquals(metrics.displayHeight * 4f / 3f, metrics.displayWidth, tolerance)
            assertTrue(metrics.controlsHeight > 0f)
        }
    }

    @Test
    fun `degenerate sizes never produce negative sections`() {
        val metrics = PortraitLayoutMetrics.compute(0f, 0f)
        listOf(
            metrics.modifierBarHeight, metrics.displayWidth, metrics.displayHeight,
            metrics.quickActionStripHeight, metrics.controlsHeight, metrics.quickActionTop,
        ).forEach { assertTrue(it >= 0f) }
    }
}
