package id.tilas.demo

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import id.tilas.demo.ui.LetterDelivery
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LetterDeliveryTest {
    @get:Rule val ui = createComposeRule()
    @Test fun reducedMotionFinishesOnceEvenAfterRecomposition() {
        var calls = 0
        val place = mutableStateOf("Tugu Pahlawan")
        ui.setContent { LetterDelivery(true, place.value, { calls++ }, animate = false) }
        ui.waitForIdle()
        ui.runOnIdle { place.value = "Demo" }
        ui.waitForIdle()
        ui.onNodeWithText("Lewati animasi").performClick()
        assertEquals(1, calls)
    }
}
