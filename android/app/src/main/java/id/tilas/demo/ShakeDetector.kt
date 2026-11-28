package id.tilas.demo

import kotlin.math.sqrt

/** One event per armed screen. Peaks need a low valley, spacing, and a short time window. */
class ShakeDetector(private val linearSensor: Boolean = false) {
    private var armed = false
    private var high = false
    private val peaks = ArrayDeque<Long>()
    private val gravity = FloatArray(3)
    private var gravityInitialized = false
    var peakCount: Int = 0; private set
    fun arm() { armed = true; high = false; peaks.clear(); peakCount = 0; gravityInitialized = false }
    fun disarm() { armed = false }
    fun sample(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        if (!armed || !x.isFinite() || !y.isFinite() || !z.isFinite()) return false
        val values = floatArrayOf(x, y, z)
        if (!linearSensor) {
            if (!gravityInitialized) { values.copyInto(gravity); gravityInitialized = true; return false }
            for (i in 0..2) { gravity[i] = 0.8f * gravity[i] + 0.2f * values[i]; values[i] -= gravity[i] }
        }
        val magnitude = sqrt(values.sumOf { (it * it).toDouble() })
        if (magnitude < 7.0) high = false
        if (magnitude < 14.0 || high) return false
        high = true
        while (peaks.isNotEmpty() && timeMs - peaks.first() > 1200) peaks.removeFirst()
        if (peaks.isNotEmpty() && timeMs - peaks.last() < 180) return false
        peaks.addLast(timeMs)
        peakCount = peaks.size
        if (peaks.size < 3) return false
        armed = false
        return true
    }
}
