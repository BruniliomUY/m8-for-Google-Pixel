package com.m8droid.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.floor

class PixelArtScalingTest {
    private val qhdScale = 1440f / 320f
    private val fhdScale = 1080f / 320f

    @Test
    fun `both pixel 7 pro resolutions need smoothing but whole scales do not`() {
        assertTrue(PixelArtScaling.needsSmoothing(qhdScale))
        assertTrue(PixelArtScaling.needsSmoothing(fhdScale))
        assertFalse(PixelArtScaling.needsSmoothing(3f))
        assertFalse(PixelArtScaling.needsSmoothing(4f))
    }

    @Test
    fun `every texel gets the same share of output pixels`() {
        listOf(qhdScale, fhdScale).forEach { scale ->
            val coverage = FloatArray(320)
            for (pixel in 0 until (320 * scale).toInt()) {
                // Weights a linear sampler gives the two nearest texel centres.
                val position = PixelArtScaling.sampleCoordinate(pixel + 0.5f, scale) - 0.5f
                val left = floor(position).toInt()
                val rightWeight = position - left
                coverage[left.coerceIn(0, 319)] += 1f - rightWeight
                coverage[(left + 1).coerceIn(0, 319)] += rightWeight
            }
            coverage.forEachIndexed { texel, covered ->
                assertEquals(scale, covered, 0.02f, "texel $texel at $scale")
            }
        }
    }

    @Test
    fun `texel interiors stay unblended`() {
        // Middle of texel 10 at 4.5x samples its exact centre.
        assertEquals(10.5f, PixelArtScaling.sampleCoordinate(10.5f * qhdScale, qhdScale), 0.0001f)
    }
}
