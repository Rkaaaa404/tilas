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
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            context.deleteDatabase(TilasDatabase.DEMO_NAME)
            // Debug tools back to the build default (on in the debug build).
            context.getSharedPreferences("tilas-demo", Context.MODE_PRIVATE).edit().clear().commit()
            // The how-to-play guide shows again, as on a first launch.
            AppSettings.init(context); AppSettings.setGuideSeen(false)
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(GrantPermissionRule.grant(android.Manifest.permission.CAMERA, android.Manifest.permission.RECORD_AUDIO)).around(cleanDatabase).around(ui)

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
    /** The envelope opens in 2D (AR is opt-in), so the letter can be accepted right away. */
    private fun openEnvelope() = click("Terima surat")
    private fun clickDesc(desc: String) { ui.waitUntil(10000) { ui.onAllNodesWithContentDescription(desc).fetchSemanticsNodes().isNotEmpty() }; ui.onAllNodesWithContentDescription(desc).onFirst().performClick(); ui.waitForIdle() }
    private fun snapshot(name: String) {
        ui.waitForIdle()
        // Compose can be idle before the display commits the newly navigated screen.
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val committed = java.util.concurrent.CountDownLatch(1)
            ui.runOnUiThread {
                val view = ui.activity.window.decorView
                view.viewTreeObserver.registerFrameCommitCallback { committed.countDown() }
                view.invalidate()
            }
            check(committed.await(5, java.util.concurrent.TimeUnit.SECONDS)) { "Screenshot frame was not committed" }
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = java.io.File(context.getExternalFilesDir(null), "$name.png")
        // Capture the display, including MapLibre's SurfaceView, without Compose forceRedraw.
        val bitmap = checkNotNull(InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot())
        try { file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        finally { bitmap.recycle() }
    }
    /** With every kecamatan listed, Bubutan may be off-screen: use the Album search; its card opens the #01–#44 grid there. */
    private fun pickBubutan() {
        clickDesc("Cari kecamatan")
        ui.onNode(hasSetTextAction()).performTextInput("Bubutan")
        click("BUBUTAN")
    }
    private fun openTuguSheet() {
        clickDesc("Album")
        pickBubutan()
        clickDesc("#01 Tugu Pahlawan")
        waitText("Tugu Pahlawan")
    }
    private fun captureTugu() {
        openTuguSheet()
        click("Teleport · debug")
        openEnvelope()
        click("Lewati")
        click("Tulisan atau prasasti")
        click("Mulai mengamati · Cap Aksara")
        click("Pakai sketsa saja")
        repeat(3) { click("Lempar dadu") }
        click("Cap & simpan kartu")
    }

    @Test fun introLeadsThroughGuideAndStaysDismissedAfterRecreation() {
        waitText("Sepucuk surat untukmu.")
        snapshot("intro-letter")
        click("Buka surat")
        waitText("Kota tertutup kabut.")
        ui.onNodeWithText("Lanjut").assertIsNotEnabled()
        clickDesc("Pilih landmark latihan")
        waitText("Tujuan ditemukan!")
        snapshot("intro-destination")
        click("Lanjut")
        waitText("Sampai? Ngobrol & foto.")
        ui.onNodeWithText("Lanjut").assertIsNotEnabled()
        clickDesc("Amati tulisan latihan")
        waitText("Detail ditemukan!")
        click("Lanjut")
        waitText("Kocok untuk cap.")
        repeat(3) { click("Lempar dadu") }
        waitText("Latihan selesai · cap siap!")
        snapshot("intro-practice")
        click("Coba lagi")
        ui.onNodeWithText("Mulai menjelajah").assertIsNotEnabled()
        repeat(3) { click("Lempar dadu") }
        waitText("Latihan selesai · cap siap!")
        click("Mulai menjelajah")
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        ui.onNodeWithText("Sepucuk surat untukmu.").assertDoesNotExist()
        ui.onNodeWithContentDescription("Album").assertExists()
    }

    @Test fun captureLandmarkLiftsFogAndSurvivesRecreation() {
        snapshot("01-welcome")
        click("Lewati panduan")
        snapshot("02-map")
        clickDesc("Album")
        snapshot("05-album-empty")
        pickBubutan()
        snapshot("05b-album-grid")
        clickDesc("#01 Tugu Pahlawan")
        waitText("Teleport · debug")
        snapshot("03-sheet")
        click("Teleport · debug")
        openEnvelope()
        waitText("Lewati")
        snapshot("04-dialogue")
        click("Lewati")
        click("Tulisan atau prasasti")
        click("Mulai mengamati · Cap Aksara")
        click("Ganti ke: Seluruh landmark dari jauh")
        click("Pakai sketsa saja")
        repeat(3) { click("Lempar dadu") }
        click("Cap & simpan kartu")
        // Reduced motion skips the transient tear/reveal stages; verify the durable reward in both modes.
        waitText("Putar kartu")
        snapshot("08-capture-inspect")
        click("Lanjut jelajah")
        waitText("Kibas kabut")
        repeat(4) { click("Kibas kabut") }
        ui.waitUntil(15000) { exists(hasTestTag("explore-tray")) }
        ui.activityRule.scenario.recreate()
        waitText("1/${DemoContent.load(ApplicationProvider.getApplicationContext()).catalog.landmarks.size} landmark", substring = true)
        clickDesc("Album")
        waitText("Tertangkap: 1")
        pickBubutan()
        waitText("1 / 2")
        snapshot("09-album-progress")
        clickDesc("#01 Tugu Pahlawan")
        waitText("Seret untuk memutar", substring = true)
        snapshot("10-album-inspect")
    }

    @Test fun capturedCardCanTravelToItsAlbumEntry() {
        click("Lewati panduan")
        captureTugu()
        waitText("Putar kartu")
        click("Lihat di Album")
        waitText("Seret untuk memutar", substring = true)
        ui.onNodeWithText("Lihat di Album").assertDoesNotExist()
    }

    @Test fun sheetOffersLocationAndTeleportWithoutPermission() {
        click("Lewati panduan")
        openTuguSheet()
        // Either state is valid: the permission may already be granted on the test device.
        ui.onNode(hasText("Aktifkan lokasi") or hasText("Lihat di peta")).assertExists()
        ui.onNodeWithText("Titik perkiraan dari OpenStreetMap · cek kondisi sekitar").assertExists()
        ui.onNodeWithText("Teleport · debug").assertIsEnabled()
        // The sheet no longer tags landmarks with a "Penjaga" chip.
        ui.onNodeWithText("Penjaga").assertDoesNotExist()
        clickDesc("Tutup detail landmark")
        ui.onNodeWithText("Teleport · debug").assertDoesNotExist()
    }

    @Test fun tripleTapAtTheTopHidesAndRestoresTheDebugTools() {
        click("Lewati panduan")
        openTuguSheet()
        ui.onNodeWithText("Teleport · debug").assertIsEnabled()
        ui.onNodeWithTag("debug-toggle").performTouchInput { click(); click(); click() }
        waitText("Mode debug nonaktif")
        ui.onNodeWithText("Teleport · debug").assertDoesNotExist()
        ui.onNodeWithTag("debug-toggle").performTouchInput { click(); click(); click() }
        waitText("Mode debug aktif")
        ui.onNodeWithText("Teleport · debug").assertIsEnabled()
    }

    @Test fun envelopeShotIsReviewedBeforeAnythingIsSaved() {
        click("Lewati panduan")
        openTuguSheet()
        click("Teleport · debug")
        waitText("Terima surat")
        // No "✉ place · sender" pill floats over the scene any more (the map sheet stays composed underneath, so match the pill).
        ui.onNodeWithText("✉", substring = true).assertDoesNotExist()
        clickDesc("Ambil screenshot")
        ui.waitUntil(10000) { exists(hasContentDescription("Simpan foto")) }
        ui.onNodeWithContentDescription("Foto pratinjau").assertExists()
        ui.onNodeWithText("Terima surat").assertDoesNotExist()
        snapshot("06-photo-review")
        clickDesc("Hapus foto")
        waitText("Terima surat")
        ui.onNodeWithContentDescription("Simpan foto").assertDoesNotExist()
    }

    @Test fun pathChoiceSurvivesRecreation() {
        click("Lewati panduan")
        openTuguSheet()
        click("Teleport · debug")
        openEnvelope()
        click("Lewati")
        click("Tulisan atau prasasti")
        click("Mulai mengamati · Cap Aksara")
        ui.activityRule.scenario.recreate()
        // The open letter survives recreation (saved route + persisted OBSERVE phase and path).
        click("Pakai sketsa saja")
        repeat(3) { click("Lempar dadu") }
        // Back returns to the map with Tugu's sheet still open; it resumes the same letter.
        ui.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        click("Lanjutkan surat")
        click("Cap & simpan kartu")
        waitText("Putar kartu")
    }
}
