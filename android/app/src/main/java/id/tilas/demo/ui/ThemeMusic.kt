package id.tilas.demo.ui

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.tilas.demo.AppSettings

/** Shared soundtrack; playback belongs to the foreground game lifecycle. */
@Composable internal fun ThemeMusic(allowed: Boolean) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val sound by AppSettings.sound.collectAsStateWithLifecycle()
    DisposableEffect(lifecycle, sound, allowed) {
        val descriptor = if (sound && allowed) runCatching {
            context.assets.openFd("audio/theme.mp3")
        }.getOrNull() else null
        if (descriptor == null) return@DisposableEffect onDispose { }
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val manager = context.getSystemService(AudioManager::class.java)
        val player = MediaPlayer()
        var ready = false
        var focused = false
        fun start() { if (ready && focused && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) player.start() }
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes).setOnAudioFocusChangeListener { change ->
                focused = change == AudioManager.AUDIOFOCUS_GAIN
                if (focused) start() else if (ready && player.isPlaying) player.pause()
            }.build()
        fun resume() {
            focused = manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            start()
        }
        player.setAudioAttributes(attributes)
        descriptor.use { player.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
        player.isLooping = true
        player.setVolume(.22f, .22f)
        player.setOnPreparedListener { ready = true; start() }
        player.setOnErrorListener { _, _, _ -> ready = false; manager.abandonAudioFocusRequest(focus); true }
        player.prepareAsync()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resume()
                Lifecycle.Event.ON_PAUSE -> {
                    if (ready && player.isPlaying) player.pause()
                    focused = false
                    manager.abandonAudioFocusRequest(focus)
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            manager.abandonAudioFocusRequest(focus)
            player.release()
        }
    }
}
