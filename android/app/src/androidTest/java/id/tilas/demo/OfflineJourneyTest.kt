package id.tilas.demo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import androidx.test.core.app.ApplicationProvider
import android.content.Context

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
        ui.onNodeWithText(text).performScrollTo().performClick()
        ui.waitForIdle()
    }
    @Test fun completeLetterAndReadAfterActivityRecreation() {
        click("Ambil surat pertama")
        // Compose idle does not wait for Room's background transaction and Flow emission.
        ui.waitUntil(10000) { ui.onAllNodesWithText("Buka surat").fetchSemanticsNodes().size == 1 }
        ui.onNodeWithText("Buka surat").assertIsNotEnabled()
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
        click("Lempar dadu")
        click("Cap & kirim surat")
        click("Balik kartu")
        ui.onNodeWithText("Pada sketsa Demo, saya menemukan garis tegak pada siluet monumen.").assertExists()
        ui.activityRule.scenario.recreate()
        click("Album (1)")
        click("Baca kartu")
        click("Balik kartu")
        ui.onNodeWithText("Pada sketsa Demo, saya menemukan garis tegak pada siluet monumen.").assertExists()
    }
    @Test fun locationWithoutPermissionStillOffersDemo() {
        click("Peta & GPS nyata")
        ui.onNodeWithText("Aktifkan lokasi").assertExists()
        ui.onNodeWithText("0 titik diterbitkan. Koordinat, akses, batas kota, dan sumber masih menunggu survei. Gunakan Peta Demo untuk bermain.").assertExists()
        click("Kembali ke Demo")
        ui.onNodeWithText("Ambil surat pertama").assertExists()
    }
}
