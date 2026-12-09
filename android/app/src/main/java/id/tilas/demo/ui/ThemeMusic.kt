package id.tilas.demo.ui

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.tilas.demo.AppSettings

private const val TARGET_VOLUME = .30f
private const val FADE_STEPS = 20
private const val FADE_STEP_MS = 30L

/** Shared soundtrack; playback belongs to the foreground game lifecycle and fades in on track changes. */
@Composable internal fun ThemeMusic(track: String, allowed: Boolean) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val music by AppSettings.music.collectAsStateWithLifecycle()
    DisposableEffect(lifecycle, music, allowed, track) {
        val descriptor = if (music && allowed) runCatching {
            context.assets.openFd(track)
        }.getOrNull() else null
        if (descriptor == null) return@DisposableEffect onDispose { }
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val manager = context.getSystemService(AudioManager::class.java)
        val player = MediaPlayer()
        val handler = Handler(Looper.getMainLooper())
        var ready = false
        var focused = false
        var disposed = false
        var step = 0
        val fade = object : Runnable {
            override fun run() {
                if (disposed || !ready) return
                step++
                val v = TARGET_VOLUME * (step / FADE_STEPS.toFloat()).coerceAtMost(1f)
                runCatching { player.setVolume(v, v) }
                if (step < FADE_STEPS) handler.postDelayed(this, FADE_STEP_MS)
            }
        }
        fun start() {
            if (!disposed && ready && focused && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                if (!player.isPlaying) player.start()
                if (step < FADE_STEPS) {
                    handler.removeCallbacks(fade)
                    handler.post(fade)
                }
            }
        }
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes).setOnAudioFocusChangeListener { change ->
                focused = change == AudioManager.AUDIOFOCUS_GAIN
                if (focused) start() else {
                    handler.removeCallbacks(fade)
                    if (!disposed && ready && player.isPlaying) player.pause()
                }
            }.build()
        fun resume() {
            focused = manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            start()
        }
        player.setAudioAttributes(attributes)
        descriptor.use { player.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
        player.isLooping = true
        player.setVolume(0f, 0f)
        player.setOnPreparedListener { ready = true; start() }
        player.setOnErrorListener { _, _, _ ->
            ready = false
            handler.removeCallbacks(fade)
            manager.abandonAudioFocusRequest(focus)
            true
        }
        player.prepareAsync()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resume()
                Lifecycle.Event.ON_PAUSE -> {
                    handler.removeCallbacks(fade)
                    if (!disposed && ready && player.isPlaying) player.pause()
                    focused = false
                    manager.abandonAudioFocusRequest(focus)
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            disposed = true
            handler.removeCallbacks(fade)
            lifecycle.removeObserver(observer)
            manager.abandonAudioFocusRequest(focus)
            player.release()
        }
    }
}
