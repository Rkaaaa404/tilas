package id.tilas.demo

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import id.tilas.demo.ui.PostalTheme
import id.tilas.demo.ui.PostcardArtwork
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PostalArtworkTest {
    @get:Rule val ui = createComposeRule()

    @Test fun allArtworkVariantsLoadAndRapidChangesKeepTheLatestCard() {
        val selection = mutableStateOf("aksara" to "Rapi")
        ui.setContent {
            PostalTheme { PostcardArtwork(selection.value.first, selection.value.second, "Surabaya · Demo") }
        }
        val fingerprints = mutableSetOf<Int>()
        fun awaitCard(path: String, variant: String): Int {
            val description = "Kartu pos Demo Surabaya · Demo, jejak $path, cap $variant"
            ui.waitUntil(10000) { ui.onAllNodesWithContentDescription(description).fetchSemanticsNodes().size == 1 }
            val pixels = ui.onNodeWithContentDescription(description).assertIsDisplayed().captureToImage().toPixelMap()
            var hash = 1
            for (y in 0 until pixels.height step 3) for (x in 0 until pixels.width step 3) {
                hash = 31 * hash + pixels[x, y].hashCode()
            }
            return hash
        }
        for (path in listOf("aksara", "pilar", "arus", "tepian")) {
            for (variant in listOf("Rapi", "Sayap", "Terbalik + panah")) {
                ui.runOnIdle { selection.value = path to variant }
                assertTrue("Artwork must differ for $path/$variant", fingerprints.add(awaitCard(path, variant)))
            }
        }
        val last = awaitCard("tepian", "Terbalik + panah")
        ui.runOnIdle { selection.value = "aksara" to "Sayap" }
        ui.runOnIdle { selection.value = "pilar" to "Rapi" }
        ui.runOnIdle { selection.value = "tepian" to "Terbalik + panah" }
        assertEquals(last, awaitCard("tepian", "Terbalik + panah"))
        assertEquals(12, fingerprints.size)
    }
}
