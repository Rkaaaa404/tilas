package id.tilas.demo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import id.tilas.demo.ui.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PaperButtonTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun pressCancellationDoesNotActivateEitherButton() {
        var actions = 0
        var albums = 0
        ui.setContent {
            PostalTheme {
                Column {
                    PostalAction("Buka surat", action = { actions++ })
                    RoundPaperButton("Album", onClick = { albums++ }) { Glyph("album") }
                    PostalAction("Menunggu", enabled = false, action = { error("Disabled button activated") })
                }
            }
        }
        val action = ui.onNodeWithText("Buka surat")
        val album = ui.onNodeWithContentDescription("Album")
        listOf(action, album).forEach { node ->
            node.performTouchInput { down(center); advanceEventTime(150); cancel() }
        }
        ui.runOnIdle { assertEquals(0, actions); assertEquals(0, albums) }
        action.performTouchInput { click() }
        album.performTouchInput { click() }
        ui.onNodeWithText("Menunggu").assertIsNotEnabled()
        ui.runOnIdle { assertEquals(1, actions); assertEquals(1, albums) }
    }
}
