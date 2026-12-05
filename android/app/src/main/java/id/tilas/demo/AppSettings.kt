package id.tilas.demo

import android.animation.ValueAnimator
import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Player settings (Pengaturan): sound, animation, haptics, and whether the how-to-play guide was seen.
 * Process-wide so non-Compose code (shake buzz, MapView haptics) can read it; [init] is idempotent.
 */
object AppSettings {
    const val PREFS = "tilas-presentation"
    private const val SOUND = "delivery-sound"
    private const val ANIMATIONS = "animations"
    private const val HAPTICS = "haptics"
    private const val GUIDE_SEEN = "guide-seen"

    private var prefs: SharedPreferences? = null
    private val _sound = MutableStateFlow(true)
    private val _animations = MutableStateFlow(true)
    private val _haptics = MutableStateFlow(true)
    private val _guideSeen = MutableStateFlow(false)
    val sound: StateFlow<Boolean> = _sound.asStateFlow()
    val animations: StateFlow<Boolean> = _animations.asStateFlow()
    val haptics: StateFlow<Boolean> = _haptics.asStateFlow()
    val guideSeen: StateFlow<Boolean> = _guideSeen.asStateFlow()

    @Synchronized fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _sound.value = p.getBoolean(SOUND, true)
        _animations.value = p.getBoolean(ANIMATIONS, true)
        _haptics.value = p.getBoolean(HAPTICS, true)
        _guideSeen.value = p.getBoolean(GUIDE_SEEN, false)
        prefs = p
    }

    fun setSound(on: Boolean) = put(_sound, SOUND, on)
    fun setAnimations(on: Boolean) = put(_animations, ANIMATIONS, on)
    fun setHaptics(on: Boolean) = put(_haptics, HAPTICS, on)
    fun setGuideSeen(seen: Boolean) = put(_guideSeen, GUIDE_SEEN, seen)

    private fun put(flow: MutableStateFlow<Boolean>, key: String, value: Boolean) {
        flow.value = value
        prefs?.edit()?.putBoolean(key, value)?.apply()
    }
}

/** Motion plays only when both the system (animator scale) and the player's Animasi setting allow it. */
fun motionOn(): Boolean = ValueAnimator.areAnimatorsEnabled() && AppSettings.animations.value
