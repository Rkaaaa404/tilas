package id.tilas.demo

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import id.tilas.demo.ui.LetterDelivery
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import android.content.Context
import android.media.MediaPlayer
import androidx.test.core.app.ApplicationProvider
import id.tilas.demo.ui.DeliveryAudio
import org.junit.Assert.assertTrue

class LetterDeliveryTest {
    @get:Rule val ui = createComposeRule()
    @Test fun reducedMotionFinishesOnceEvenAfterRecomposition() {
        var calls = 0
        val place = mutableStateOf("Tugu Pahlawan")
        ui.setContent { LetterDelivery("penjaga-tugu", place.value, { calls++ }, animate = false) }
        ui.waitForIdle()
        ui.runOnIdle { place.value = "Jembatan Merah" }
        ui.waitForIdle()
        ui.onNodeWithTag("letter-delivery").performClick()
        assertEquals(1, calls)
    }

    @Test fun soundChoicePersistsAndCueHasMatchingDuration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences(AppSettings.PREFS, 0)
        AppSettings.init(context)
        try {
            // Sound now lives in Pengaturan; the letter scene only reads it.
            AppSettings.setSound(false)
            ui.setContent { LetterDelivery("penjaga-tugu", "Tugu Pahlawan", {}, animate = false) }
            AppSettings.setSound(true)
            ui.waitForIdle()
            assertTrue(prefs.getBoolean("delivery-sound", false))
            val player = MediaPlayer.create(context, R.raw.letter_delivery)
            try { assertTrue(player.duration in 4190..4210) } finally { player.release() }
            val audio = DeliveryAudio(context)
            audio.pause(); audio.release(); audio.release(); audio.pause()
        } finally { AppSettings.setSound(true) }
    }
}
