package id.tilas.demo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import id.tilas.demo.ui.LandmarkGreeting
import id.tilas.demo.ui.PaperWhite
import id.tilas.demo.ui.paperEntrance
import id.tilas.demo.ui.Red
import androidx.compose.foundation.clickable
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class LandmarkGreetingTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>(effectContext = object : MotionDurationScale {
        override val scaleFactor = 1f
    })

    private fun show(animate: Boolean) {
        val landmark = DemoContent.load(ui.activity).catalog.landmarks.first()
        ui.mainClock.autoAdvance = false
        ui.setContent {
            Box(Modifier.size(120.dp, 150.dp).background(PaperWhite).testTag("stage"), contentAlignment = Alignment.Center) {
                LandmarkGreeting(landmark, false, Modifier.size(80.dp, 96.dp), replayable = true, animate = animate)
            }
        }
        ui.waitForIdle()
        ui.mainClock.advanceTimeByFrame()
    }
    private fun frame() = ui.onNodeWithTag("stage").captureToImage().asAndroidBitmap()

    @Test fun greetingMovesThenSettlesExactlyBackToRest() {
        show(true)
        val rest = frame()
        ui.mainClock.advanceTimeBy(350)
        assertFalse("Greeting must visibly move", rest.sameAs(frame()))
        ui.mainClock.advanceTimeBy(1500)
        assertTrue("No perpetual motion or displaced resting sprite", rest.sameAs(frame()))
    }

    @Test fun reducedMotionStaysStillAndReplayIsAccessible() {
        show(false)
        val rest = frame()
        ui.onNode(hasClickAction()).assertHasClickAction().performClick()
        ui.mainClock.advanceTimeBy(2000)
        assertTrue(rest.sameAs(frame()))
    }

    @Test fun paperArrivalRemainsClickableAndComesToRest() {
        var clicks = 0
        ui.mainClock.autoAdvance = false
        ui.setContent {
            Box(Modifier.size(120.dp, 150.dp).background(PaperWhite).testTag("stage")) {
                Box(Modifier.size(80.dp).paperEntrance("letter", animate = true)
                    .background(Red).testTag("letter").clickable { clicks++ })
            }
        }
        ui.waitForIdle()
        ui.mainClock.advanceTimeByFrame()
        val arriving = frame()
        ui.onNodeWithTag("letter").performClick()
        ui.runOnIdle { assertEquals(1, clicks) }
        ui.mainClock.advanceTimeBy(1000)
        val resting = frame()
        assertFalse(arriving.sameAs(resting))
        ui.mainClock.advanceTimeBy(1000)
        assertTrue(resting.sameAs(frame()))
    }

    @Test fun reducedMotionPaperIsImmediatelyAtRest() {
        ui.mainClock.autoAdvance = false
        ui.setContent {
            Box(Modifier.size(120.dp, 150.dp).background(PaperWhite).testTag("stage")) {
                Box(Modifier.size(80.dp).paperEntrance("letter", animate = false).background(Red))
            }
        }
        val first = frame()
        ui.mainClock.advanceTimeBy(1000)
        assertTrue(first.sameAs(frame()))
    }
}
