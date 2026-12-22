package com.m8droid.ui

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.view.WindowInsets
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Checks real on-screen bounds. CI runs it on a Pixel 7 Pro profile with the
 * camera cutout enabled, at both resolutions and both navigation modes.
 */
@RunWith(AndroidJUnit4::class)
class DeviceLayoutTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun launchApp() {
        device.wakeUp()
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        find(By.res(LayoutTestTags.DISPLAY))
    }

    @Test
    fun mainScreenSectionsClearSystemBarsAndEachOther() {
        val header = boundsOf(LayoutTestTags.HEADER_CONTENT)
        val pills = boundsOf(LayoutTestTags.MODIFIER_BAR)
        val display = boundsOf(LayoutTestTags.DISPLAY)
        val controls = boundsOf(LayoutTestTags.CONTROLS)
        val (top, bottom) = systemInsets()
        val report = "insets=$top/$bottom header=$header pills=$pills display=$display controls=$controls"

        assertTrue("No status bar or cutout inset: $report", top > 0)
        assertTrue("Header under the camera: $report", header.top >= top)
        assertTrue("Pills over the header: $report", pills.top >= header.bottom)
        assertTrue("Pills over the display: $report", pills.bottom <= display.top + 1)
        assertTrue("Display over the controls: $report", display.bottom <= controls.top + 1)
        assertTrue("Controls under navigation: $report", controls.bottom <= device.displayHeight - bottom + 1)
        assertEquals("Display not full width: $report", device.displayWidth.toFloat(), display.width().toFloat(), 3f)
        assertEquals("Aspect ratio: $report", 4f / 3f, display.width() / display.height().toFloat(), 0.01f)
    }

    @Test
    fun captureEveryScreen() {
        Thread.sleep(SETTLE_MILLIS)
        capture("main")
        listOf("Files", "Settings", "Help", "Academy").forEach { name ->
            launchApp()
            find(By.desc(name)).click()
            Thread.sleep(SETTLE_MILLIS)
            capture(name.lowercase())
        }
    }

    private fun find(selector: BySelector) =
        device.wait(Until.findObject(selector), TIMEOUT_MILLIS).also { assertNotNull("Missing $selector", it) }!!

    private fun boundsOf(tag: String): Rect = find(By.res(tag)).visibleBounds

    private fun systemInsets(): Pair<Int, Int> {
        val windowManager = context.getSystemService(WindowManager::class.java)
        val insets = windowManager.maximumWindowMetrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
        )
        return insets.top to insets.bottom
    }

    private fun capture(name: String) {
        val folder = File(context.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        assertTrue("Screenshot failed: $name", device.takeScreenshot(File(folder, "$name.png")))
    }

    private companion object {
        const val TIMEOUT_MILLIS = 30_000L
        const val SETTLE_MILLIS = 3_000L
    }
}
