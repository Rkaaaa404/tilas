package id.tilas.demo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.compose.ui.graphics.asAndroidBitmap

class OfflineJourneyTest {
    private val ui = createAndroidComposeRule<MainActivity>()
    private val cleanDatabase = object : ExternalResource() {
        override fun before() {
            ApplicationProvider.getApplicationContext<Context>().deleteDatabase(TilasDatabase.DEMO_NAME)
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(cleanDatabase).around(ui)
    private fun click(text: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        val node = ui.onNodeWithText(text)
        if (!node.isDisplayed()) node.performScrollTo()
        ui.waitUntil(10000) { ui.onAllNodes(hasText(text) and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        node.performClick()
        ui.waitForIdle()
    }
    private fun snapshot(name: String) {
        ui.waitUntil(10000) { ui.onAllNodesWithText("Menyiapkan kartu…").fetchSemanticsNodes().isEmpty() }
        ui.waitForIdle()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = java.io.File(context.getExternalFilesDir(null), "$name.png")
        // Capture the synchronized Compose root instead of the previous compositor frame.
        ui.onRoot().captureToImage().asAndroidBitmap().let { bitmap ->
            file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    @Test fun completeLetterAndReadAfterActivityRecreation() {
        snapshot("01-welcome")
        click("Ambil surat pertama")
        // Compose idle does not wait for Room's background transaction and Flow emission.
        ui.waitUntil(10000) { ui.onAllNodesWithText("Buka surat").fetchSemanticsNodes().size == 1 }
        ui.onNodeWithText("Buka surat").assertIsNotEnabled()
        click("Kontrol Demo")
        snapshot("02-arrival")
        click("Bacaan di luar (Demo)")
        click("Bacaan di dalam (Demo)")
        ui.onNodeWithText("Buka surat").assertIsNotEnabled()
        click("Akurasi buruk (Demo)")
        click("Bacaan di dalam (Demo)")
        ui.onNodeWithText("Buka surat").assertIsNotEnabled()
        click("Bacaan di dalam (Demo)")
        ui.waitUntil(10000) {
            ui.onAllNodesWithText("Kedatangan Demo tersimpan • surat tetap terbuka meski keluar radius").fetchSemanticsNodes().size == 1
        }
        click("Bacaan di luar (Demo)")
        ui.onNodeWithText("Buka surat").assertIsEnabled()
        click("Buka surat")
        click("Simpan kata · Cap Aksara")
        click("Ganti: Simpan bentuk")
        click("Gunakan sketsa ini")
        ui.waitUntil(10000) { ui.onAllNodesWithText("Lempar dadu").fetchSemanticsNodes().size == 1 }
        snapshot("03-stamp")
        ui.onAllNodesWithContentDescription("Halimun, kabut yang menunggu tera cap").assertCountEquals(2)
        click("Lempar dadu")
        ui.waitUntil(10000) { ui.onAllNodesWithText("Cap & kirim surat").fetchSemanticsNodes().size == 1 }
        ui.onAllNodesWithContentDescription("Halimun, kabut yang menunggu tera cap").assertCountEquals(0)
        snapshot("07-stamp-revealed")
        click("Cap & kirim surat")
        ui.waitUntil(10000) { ui.onAllNodesWithText("Surat telah sampai.").fetchSemanticsNodes().size == 1 }
        snapshot("04-postcard")
        click("Balik kartu")
        ui.onNodeWithText("Pada sketsa Demo, saya menemukan garis tegak pada siluet monumen.").assertExists()
        ui.activityRule.scenario.recreate()
        click("Album (1)")
        click("Baca kartu")
        click("Balik kartu")
        ui.onNodeWithText("Pada sketsa Demo, saya menemukan garis tegak pada siluet monumen.").assertExists()
    }
    @Test fun locationWithoutPermissionStillOffersDemo() {
        ui.onNodeWithContentDescription("Peta & GPS nyata").performClick()
        ui.onNodeWithText("Aktifkan lokasi").assertExists()
        ui.onNodeWithText("0 titik diterbitkan. Koordinat, akses, batas kota, dan sumber masih menunggu survei. Gunakan Peta Demo untuk bermain.").assertExists()
        click("Kembali ke Demo")
        ui.onNodeWithText("Ambil surat pertama").assertExists()
    }
    @Test fun aksaraChoiceSurvivesRecreationAndAlbumRoundTrip() {
        click("Ambil surat pertama")
        click("Kontrol Demo")
        click("Bacaan di dalam (Demo)")
        click("Bacaan di dalam (Demo)")
        click("Buka surat")
        click("Simpan kata · Cap Aksara")
        ui.activityRule.scenario.recreate()
        ui.waitUntil(10000) { ui.onAllNodesWithText("SURABAYA").fetchSemanticsNodes().size == 1 }
        ui.onNodeWithText("SURABAYA").assertExists()
        click("Gunakan sketsa ini")
        click("Lempar dadu")
        click("Cap & kirim surat")
        click("Album (1)")
        click("Baca kartu")
        click("Balik kartu")
        ui.onNodeWithText("Pada sketsa Demo, saya menemukan kata SURABAYA pada sebuah papan.").assertExists()
        click("Lihat depan")
        ui.waitUntil(10000) {
            ui.onAllNodes(hasContentDescription("Kartu pos Demo Surabaya · Demo, jejak aksara, cap", substring=true)).fetchSemanticsNodes().size == 1
        }
        snapshot("06-aksara-restored")
    }
    @Test fun landscapeHeaderStaysInsideSystemInsets() {
        ui.runOnIdle { ui.activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        try {
            ui.waitUntil(10000) { ui.activity.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE }
            ui.waitForIdle()
            val decor = ui.activity.window.decorView
            val insets = requireNotNull(androidx.core.view.ViewCompat.getRootWindowInsets(decor))
                .getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            val label = ui.onNodeWithText("Demo · Surabaya").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertTrue("Header overlaps system navigation", label.right <= decor.width - insets.right + 1)
            snapshot("05-landscape-header")
        } finally {
            ui.runOnIdle { ui.activity.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        }
    }
}
