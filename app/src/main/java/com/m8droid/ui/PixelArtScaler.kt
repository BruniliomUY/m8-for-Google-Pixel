package com.m8droid.ui

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * Sharp-bilinear upscaling for the 320x240 display.
 *
 * Nearest-neighbour is only even at whole-number scales. A Pixel 7 Pro is 1440
 * or 1080 px wide (4.5x or 3.375x), so some font columns come out one pixel
 * wider than others. This shader keeps texel interiors flat and blends only the
 * single output pixel that straddles two texels, so every texel looks the same
 * width without the blur of plain bilinear filtering.
 *
 * AGSL needs API 33; older devices keep nearest-neighbour.
 */
object PixelArtScaling {
    private const val EPSILON = 0.001f

    val isShaderSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /** Whole-number scales are already exact with nearest-neighbour. */
    fun needsSmoothing(scale: Float): Boolean =
        scale > 1f && kotlin.math.abs(scale - kotlin.math.round(scale)) > EPSILON

    /**
     * Source coordinate to sample, on one axis, for the output pixel centre
     * [outputPx]. JVM reference for the AGSL below; keep the two in step.
     */
    fun sampleCoordinate(outputPx: Float, scale: Float): Float {
        val texel = outputPx / scale
        val base = kotlin.math.floor(texel)
        val fraction = texel - base
        return base +
            (fraction * scale).coerceIn(0f, 0.5f) +
            ((fraction - 1f) * scale + 0.5f).coerceIn(0f, 0.5f)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class SharpBilinearShader {
    private val shader = RuntimeShader(SOURCE)

    fun configure(bitmap: Bitmap, scaleX: Float, scaleY: Float): Shader {
        val source = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            filterMode = BitmapShader.FILTER_MODE_LINEAR
        }
        shader.setInputShader("source", source)
        shader.setFloatUniform("scale", scaleX, scaleY)
        return shader
    }

    private companion object {
        const val SOURCE = """
            uniform shader source;
            uniform float2 scale;

            half4 main(float2 position) {
                float2 texel = position / scale;
                float2 base = floor(texel);
                float2 fraction = texel - base;
                float2 blend = clamp(fraction * scale, 0.0, 0.5)
                    + clamp((fraction - 1.0) * scale + 0.5, 0.0, 0.5);
                return source.eval(base + blend);
            }
        """
    }
}
