package id.tilas.demo

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import id.tilas.demo.ui.KeeperPortrait
import org.junit.Rule
import org.junit.Test

class KeeperPortraitTest {
    @get:Rule val ui = createComposeRule()

    @Test fun pixelKeeperRendersWithItsDescription() {
        ui.setContent { KeeperPortrait("penjaga-tugu", Modifier.size(230.dp), "Penjaga Tugu", mood = "sad") }
        ui.onNodeWithContentDescription("Penjaga Tugu").assertIsDisplayed()
    }
}
