package id.tilas.demo

import kotlin.math.sqrt

/**
 * Counts three separate shakes, like a Pokéball wobbling three times. A shake is a burst of motion with at least one
 * peak ≥ 14 m/s²; continuous shaking stays one burst until the phone is calm (< 7 m/s²) for [CALM_MS].
 * Arming starts inside a burst so motion already in progress is absorbed until the phone settles for [CALM_MS].
 * The third shake disarms the detector until [arm] is called again.
 */
class ShakeDetector(private val linearSensor: Boolean = false) {
    private var armed = false
    private var burst = false
    private var awaitingFirstSample = false
    private var lastActiveMs = 0L
    private val gravity = FloatArray(3)
    private var gravityInitialized = false
    var count: Int = 0; private set
    fun arm() { armed = true; burst = true; awaitingFirstSample = true; count = 0; gravityInitialized = false }
    fun disarm() { armed = false }

    /** Returns the new shake count (1..[SHAKES]) when this sample starts a shake, otherwise 0. */
    fun sample(x: Float, y: Float, z: Float, timeMs: Long): Int {
        if (!armed || !x.isFinite() || !y.isFinite() || !z.isFinite()) return 0
        if (awaitingFirstSample) { lastActiveMs = timeMs; awaitingFirstSample = false }
        val values = floatArrayOf(x, y, z)
        if (!linearSensor) {
            if (!gravityInitialized) { values.copyInto(gravity); gravityInitialized = true; return 0 }
            for (i in 0..2) { gravity[i] = 0.8f * gravity[i] + 0.2f * values[i]; values[i] -= gravity[i] }
        }
        val magnitude = sqrt(values.sumOf { (it * it).toDouble() })
        if (burst && timeMs - lastActiveMs >= CALM_MS) burst = false
        if (magnitude >= 7.0) lastActiveMs = timeMs
        if (magnitude < 14.0 || burst) return 0
        burst = true
        count++
        if (count >= SHAKES) armed = false
        return count
    }

    companion object {
        const val SHAKES = 3
        const val CALM_MS = 250L
    }
}
