package id.tilas.demo

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import id.tilas.demo.ui.LetterDelivery
import id.tilas.demo.ui.DiceStage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertTrue

/** Keep motion enabled even on the reduced-motion acceptance emulator. */
@OptIn(ExperimentalTestApi::class)
@androidx.test.filters.SdkSuppress(minSdkVersion = 29)
class LetterMotionTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>(effectContext = object : MotionDurationScale {
        override val scaleFactor = 1f
    })

    private class Owner : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle = registry
    }

    @Test fun rollArrivingDuringShakeStillLandsOnce() {
        val previous = AppSettings.animations.value
        AppSettings.setAnimations(true)
        try {
            ui.mainClock.autoAdvance = false
            val shakes = mutableIntStateOf(0)
            val roll = mutableStateOf<Int?>(null)
            var calls = 0
            ui.setContent { DiceStage(shakes.intValue, roll.value, { calls++ }) }
            ui.runOnIdle { shakes.intValue = 3 }
            ui.mainClock.advanceTimeBy(32)
            ui.runOnIdle { roll.value = 4 }
            ui.mainClock.advanceTimeBy(5000)
            ui.runOnIdle { assertEquals(1, calls) }
            ui.onNodeWithContentDescription("Dadu 4").assertExists()
            ui.mainClock.advanceTimeBy(2000)
            ui.runOnIdle { assertEquals(1, calls) }
        } finally { AppSettings.setAnimations(previous) }
    }

    private fun snapshot(name: String) {
        ui.waitForIdle()
        val committed = CountDownLatch(1)
        ui.runOnUiThread {
            val view = ui.activity.window.decorView
            view.viewTreeObserver.registerFrameCommitCallback { committed.countDown() }
            view.invalidate()
        }
        assertTrue("Screenshot requires a committed rendered frame", committed.await(5, TimeUnit.SECONDS))
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = checkNotNull(InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot())
        try { File(context.getExternalFilesDir(null), "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        } } finally { bitmap.recycle() }
    }

    @Test fun activeMotionPausesInBackgroundAndCompletesOnce() {
        ui.mainClock.autoAdvance = false
        val owner = Owner()
        var calls = 0
        ui.runOnUiThread { owner.registry.currentState = Lifecycle.State.RESUMED }
        ui.setContent { CompositionLocalProvider(LocalLifecycleOwner provides owner) {
            LetterDelivery("penjaga-tugu", "Tugu Pahlawan", { calls++ }, animate = true)
        } }
        ui.waitForIdle()
        ui.mainClock.advanceTimeByFrame()
        ui.mainClock.advanceTimeBy(1000)
        ui.runOnIdle { assertEquals(0, calls) }
        snapshot("12-delivery-arrival")
        ui.runOnUiThread { owner.registry.currentState = Lifecycle.State.STARTED }
        ui.mainClock.advanceTimeBy(6000)
        ui.runOnIdle { assertEquals(0, calls) }
        ui.runOnUiThread { owner.registry.currentState = Lifecycle.State.RESUMED }
        ui.waitForIdle()
        ui.mainClock.advanceTimeByFrame()
        ui.mainClock.advanceTimeBy(1500)
        ui.runOnIdle { assertEquals(0, calls) }
        snapshot("13-delivery-letter")
        ui.mainClock.advanceTimeBy(4000)
        ui.runOnIdle { assertEquals(1, calls) }
        ui.onNodeWithTag("letter-delivery").performClick()
        ui.runOnIdle { assertEquals(1, calls) }
    }

    @Test fun skipDuringActiveMotionDoesNotCompleteAgainAtTheEnd() {
        ui.mainClock.autoAdvance = false
        var calls = 0
        ui.setContent { LetterDelivery(null, "Tugu Pahlawan", { calls++ }, animate = true) }
        ui.waitForIdle()
        ui.mainClock.advanceTimeByFrame()
        ui.mainClock.advanceTimeBy(500)
        ui.runOnIdle { assertEquals(0, calls) }
        ui.onNodeWithTag("letter-delivery").performClick()
        ui.runOnIdle { assertEquals(1, calls) }
        ui.mainClock.advanceTimeBy(5000)
        ui.runOnIdle { assertEquals(1, calls) }
    }
}
