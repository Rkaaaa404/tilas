package id.tilas.demo.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import id.tilas.demo.R

/** Short local cue; the scene owns its lifetime, never a background service. */
internal class DeliveryAudio(context: Context) {
    private var released = false
    private val manager = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val player = MediaPlayer.create(context, R.raw.letter_delivery, attributes, 0)
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(attributes).setOnAudioFocusChangeListener { change ->
            if (change != AudioManager.AUDIOFOCUS_GAIN) pause()
        }.build()

    fun playAt(milliseconds: Int) {
        if (released) return
        val audio = player ?: return
        if (manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            audio.seekTo(milliseconds.coerceIn(0, audio.duration))
            audio.setVolume(.45f, .45f)
            audio.start()
        }
    }
    fun pause() {
        if (released) return
        player?.let { if (it.isPlaying) it.pause() }
        manager.abandonAudioFocusRequest(focus)
    }
    fun release() { if (!released) { pause(); released = true; player?.release() } }
}
