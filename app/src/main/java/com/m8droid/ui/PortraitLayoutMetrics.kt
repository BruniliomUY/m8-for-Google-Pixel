package com.m8droid.ui

import kotlin.math.min

/**
 * Vertical split of the area below the header, top to bottom:
 *
 *     modifier bar | display | quick-action strip | controls
 *
 * Heights are plain dp values so the arithmetic is testable on the JVM.
 *
 * The display takes the full width whenever that leaves the controls a usable
 * height. On tall phones (Pixel 7 Pro, 19.5:9) the leftover height becomes the
 * quick-action strip and larger buttons instead of black bars.
 */
data class PortraitLayoutMetrics(
    val modifierBarHeight: Float,
    val displayWidth: Float,
    val displayHeight: Float,
    val quickActionStripHeight: Float,
    val controlsHeight: Float,
) {
    /**
     * Top of the quick-action bar. It ends where the controls start; when the
     * strip is too short to hold it, it overlaps the display, never the keys.
     */
    val quickActionTop: Float
        get() = (modifierBarHeight + displayHeight + quickActionStripHeight - QUICK_ACTION_HEIGHT)
            .coerceAtLeast(0f)

    companion object {
        const val DISPLAY_ASPECT = 320f / 240f
        const val MODIFIER_BAR_HEIGHT = 58f
        const val QUICK_ACTION_HEIGHT = 64f

        /** Below this the 3-row button grid gets cramped. */
        const val COMFORTABLE_CONTROLS_HEIGHT = 280f

        fun compute(
            availableWidth: Float,
            availableHeight: Float,
            showsModifierBar: Boolean = M8MainLayout.showsStickyModifierBar,
        ): PortraitLayoutMetrics {
            val width = availableWidth.coerceAtLeast(0f)
            val height = availableHeight.coerceAtLeast(0f)
            val bar = if (showsModifierBar) min(MODIFIER_BAR_HEIGHT, height) else 0f

            // Short screens fall back to the proportional split.
            val controlsShare = M8MainLayout.controlsWeight /
                (M8MainLayout.controlsWeight + M8MainLayout.displayWeight)
            val minControls = min(COMFORTABLE_CONTROLS_HEIGHT, (height - bar) * controlsShare)

            val displayHeight = min(width / DISPLAY_ASPECT, height - bar - minControls)
            val belowDisplay = height - bar - displayHeight
            val strip = (belowDisplay - minControls).coerceIn(0f, QUICK_ACTION_HEIGHT)

            return PortraitLayoutMetrics(
                modifierBarHeight = bar,
                displayWidth = displayHeight * DISPLAY_ASPECT,
                displayHeight = displayHeight,
                quickActionStripHeight = strip,
                controlsHeight = belowDisplay - strip,
            )
        }
    }
}
