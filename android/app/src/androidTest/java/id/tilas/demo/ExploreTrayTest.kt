package id.tilas.demo

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import id.tilas.demo.ui.ExploreTray
import id.tilas.demo.ui.PostalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ExploreTrayTest {
    @get:Rule val ui = createComposeRule()

    @Test fun selectionUsesCatalogIdAndCompletedLandmarkLeavesSuggestions() {
        val content = DemoContent.load(ApplicationProvider.getApplicationContext())
        val landmarks = content.catalog.landmarks.take(3)
        val captured = mutableStateOf(emptySet<String>())
        var selected: String? = null
        ui.setContent { PostalTheme {
            ExploreTray(landmarks, captured.value, null) { selected = it }
        } }
        ui.onNodeWithText("Pilihan jelajah · lokasi belum tersedia").assertExists()
        ui.onNodeWithText(landmarks.first().name).performClick()
        assertEquals(landmarks.first().id, selected)
        ui.runOnIdle { captured.value = setOf(landmarks.first().id) }
        ui.onNodeWithText(landmarks.first().name).assertDoesNotExist()
        ui.onNodeWithText(landmarks[1].name).assertExists()
    }

    @Test fun shortAndLongNamesGiveIdenticalCards() {
        val content = DemoContent.load(ApplicationProvider.getApplicationContext())
        // Tugu Pahlawan (one line) next to Kantor Gubernur Jawa Timur (two lines).
        val landmarks = listOf(content.landmark("tugu-pahlawan"), content.landmark("kantor-gubernur"))
        ui.setContent { PostalTheme { ExploreTray(landmarks, emptySet(), null) { } } }
        val sizes = ui.onAllNodesWithTag("tray-card").fetchSemanticsNodes().map { it.size }
        assertEquals(2, sizes.size)
        assertEquals(sizes[0], sizes[1])
    }
}
