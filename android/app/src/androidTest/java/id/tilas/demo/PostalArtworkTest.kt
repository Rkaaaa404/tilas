package id.tilas.demo

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import id.tilas.demo.ui.PostalTheme
import id.tilas.demo.ui.PostcardArtwork
import id.tilas.demo.ui.AlbumScreen
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PostalArtworkTest {
    @get:Rule val ui = createComposeRule()

    @Test fun largeTextKeepsAlbumHeaderSeparatedOnNarrowScreen() {
        var minimumGap = 0f
        val content = DemoContent.load(ApplicationProvider.getApplicationContext())
        val state = GameState(true, progress = Progress.of(content.regions, content.catalog, emptyMap()))
        ui.setContent {
            val density = LocalDensity.current.density
            minimumGap = 12 * density
            CompositionLocalProvider(LocalDensity provides Density(density, 1.5f)) {
                PostalTheme {
                    Box(Modifier.width(360.dp)) { AlbumScreen(content, state, null, {}, {}, onClose = {}) }
                }
            }
        }
        val title = ui.onNodeWithText("ALBUM").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val count = ui.onNodeWithText("Tertangkap: 0").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Large text must retain a gap between title and count", count.left - title.right >= minimumGap - 1)
    }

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
