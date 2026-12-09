package id.tilas.demo

import android.animation.ValueAnimator
import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Player settings (Pengaturan): music, sound effects, animation, haptics, and whether the how-to-play guide was seen.
 * Process-wide so non-Compose code (shake buzz, MapView haptics) can read it; [init] is idempotent.
 */
object AppSettings {
    const val PREFS = "tilas-presentation"
    private const val MUSIC = "delivery-sound"
    private const val EFFECTS = "effects"
    private const val ANIMATIONS = "animations"
    private const val HAPTICS = "haptics"
    private const val GUIDE_SEEN = "guide-seen"

    private var prefs: SharedPreferences? = null
    private val _music = MutableStateFlow(true)
    private val _effects = MutableStateFlow(true)
    private val _animations = MutableStateFlow(true)
    private val _haptics = MutableStateFlow(true)
    private val _guideSeen = MutableStateFlow(false)
    val music: StateFlow<Boolean> = _music.asStateFlow()
    val effects: StateFlow<Boolean> = _effects.asStateFlow()
    val animations: StateFlow<Boolean> = _animations.asStateFlow()
    val haptics: StateFlow<Boolean> = _haptics.asStateFlow()
    val guideSeen: StateFlow<Boolean> = _guideSeen.asStateFlow()

    @Synchronized fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val musicOn = p.getBoolean(MUSIC, true)
        _music.value = musicOn
        _effects.value = p.getBoolean(EFFECTS, musicOn)
        _animations.value = p.getBoolean(ANIMATIONS, true)
        _haptics.value = p.getBoolean(HAPTICS, true)
        _guideSeen.value = p.getBoolean(GUIDE_SEEN, false)
        prefs = p
    }

    fun setMusic(on: Boolean) = put(_music, MUSIC, on)
    fun setEffects(on: Boolean) = put(_effects, EFFECTS, on)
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
