package id.tilas.demo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule

/** The map-first Demo journey: Wilayah → landmark sheet → teleport → VN → sketch → stamp → capture → fog lifts. */
class OfflineJourneyTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val cleanDatabase = object : ExternalResource() {
        override fun before() { ApplicationProvider.getApplicationContext<Context>().deleteDatabase(TilasDatabase.DEMO_NAME) }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(GrantPermissionRule.grant(android.Manifest.permission.CAMERA)).around(cleanDatabase).around(ui)

    private fun waitText(text: String, substring: Boolean = false) =
        ui.waitUntil(15000) { ui.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty() }
    private fun click(text: String) {
        waitText(text)
        ui.waitUntil(10000) { ui.onAllNodes(hasText(text) and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        val node = ui.onAllNodes(hasText(text) and isEnabled()).onFirst()
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        ui.waitForIdle()
    }
    private fun exists(m: SemanticsMatcher) = ui.onAllNodes(m).fetchSemanticsNodes().isNotEmpty()
    /** ENVELOPE: AR (when ARCore is installed) offers "Lanjut 2D"; otherwise the 2D scene shows directly. */
    private fun openEnvelope() {
        ui.waitUntil(15000) { exists(hasText("Lanjut 2D")) || exists(hasText("Terima surat") and isEnabled()) }
        if (exists(hasText("Lanjut 2D"))) click("Lanjut 2D")
        click("Terima surat")
    }
    private fun clickDesc(desc: String) { ui.waitUntil(10000) { ui.onAllNodesWithContentDescription(desc).fetchSemanticsNodes().isNotEmpty() }; ui.onAllNodesWithContentDescription(desc).onFirst().performClick(); ui.waitForIdle() }
    private fun snapshot(name: String) {
        ui.waitForIdle()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = java.io.File(context.getExternalFilesDir(null), "$name.png")
        // Capture the display, including MapLibre's SurfaceView, without Compose forceRedraw.
        val bitmap = checkNotNull(InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot())
        try { file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        finally { bitmap.recycle() }
    }
    /** With every kecamatan listed, Bubutan may be off-screen: use the Wilayah search. */
    private fun pickBubutan() {
        clickDesc("Cari kecamatan")
        ui.onNode(hasSetTextAction()).performTextInput("Bubutan")
        click("BUBUTAN")
    }
    private fun openTuguSheet() {
        clickDesc("Wilayah")
        pickBubutan()
        waitText("Tugu Pahlawan")
    }
    private fun captureTugu() {
        openTuguSheet()
        click("Teleport · debug")
        openEnvelope()
        click("Lewati")
        click("Simpan kata · jalur Aksara")
        click("Mulai mengamati · Cap Aksara")
        click("Gunakan sketsa ini")
        click("Lempar dadu")
        click("Tera cap & tangkap")
    }

    @Test fun captureLandmarkLiftsFogAndSurvivesRecreation() {
        snapshot("01-welcome")
        click("Mulai menjelajah")
        snapshot("02-map")
        clickDesc("Wilayah")
        snapshot("05-wilayah-empty")
        pickBubutan()
        waitText("Teleport · debug")
        snapshot("03-sheet")
        click("Teleport · debug")
        openEnvelope()
        waitText("Lewati")
        snapshot("04-dialogue")
        click("Lewati")
        click("Simpan kata · jalur Aksara")
        click("Mulai mengamati · Cap Aksara")
        click("Ganti: Simpan bentuk")
        click("Gunakan sketsa ini")
        ui.onAllNodesWithContentDescription("Halimun, kabut yang menunggu tera cap").assertCountEquals(2)
        click("Lempar dadu")
        click("Tera cap & tangkap")
        // Reduced motion skips the transient tear/reveal stages; verify the durable reward in both modes.
        waitText("Putar kartu")
        snapshot("08-capture-inspect")
        click("Lanjut jelajah")
        ui.waitUntil(15000) { exists(hasTestTag("explore-tray")) }
        ui.activityRule.scenario.recreate()
        waitText("1/${DemoContent.load(ApplicationProvider.getApplicationContext()).catalog.landmarks.size} landmark", substring = true)
        clickDesc("Wilayah")
        waitText("1 / 2")
        snapshot("09-wilayah-progress")
        clickDesc("Tutup")
        clickDesc("Album")
        click("Tugu Pahlawan")
        waitText("Seret untuk memutar", substring = true)
        snapshot("10-album-inspect")
    }

    @Test fun sheetOffersLocationAndTeleportWithoutPermission() {
        click("Mulai menjelajah")
        openTuguSheet()
        // Either state is valid: the permission may already be granted on the test device.
        ui.onNode(hasText("Aktifkan lokasi") or hasText("Pusatkan peta")).assertExists()
        ui.onNodeWithText("Belum disurvei · bukan petunjuk navigasi").assertExists()
        ui.onNodeWithText("Teleport · debug").assertIsEnabled()
    }

    @Test fun pathChoiceSurvivesRecreation() {
        click("Mulai menjelajah")
        openTuguSheet()
        click("Teleport · debug")
        openEnvelope()
        click("Lewati")
        click("Simpan kata · jalur Aksara")
        click("Mulai mengamati · Cap Aksara")
        ui.activityRule.scenario.recreate()
        // The open letter survives recreation (saved route + persisted OBSERVE phase and path).
        click("Gunakan sketsa ini")
        click("Lempar dadu")
        // Back returns to the map with Tugu's sheet still open; it resumes the same letter.
        ui.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        click("Lanjutkan surat")
        click("Tera cap & tangkap")
        waitText("Putar kartu")
    }

    @Test fun landscapeChipsStayInsideSystemInsets() {
        click("Mulai menjelajah")
        ui.runOnIdle { ui.activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        try {
            ui.waitUntil(10000) { ui.activity.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE }
            ui.waitForIdle()
            val decor = ui.activity.window.decorView
            val insets = requireNotNull(androidx.core.view.ViewCompat.getRootWindowInsets(decor)).getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            val chip = ui.onNodeWithText("Tilas").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertTrue("Chip overlaps system bars", chip.left >= insets.left - 1 && chip.top >= insets.top - 1)
            snapshot("11-landscape")
        } finally {
            ui.runOnIdle { ui.activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        }
    }
}
