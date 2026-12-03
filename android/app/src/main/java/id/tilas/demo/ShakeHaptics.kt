package id.tilas.demo

/** Haptic pattern for the three-shake roll: each shake is felt more than the last, the landing most of all. */
object ShakeHaptics {
    /** (duration ms, amplitude 1..255) for shake n = 1..[ShakeDetector.SHAKES]. */
    fun pulse(n: Int): Pair<Long, Int> {
        require(n in 1..ShakeDetector.SHAKES) { "kocokan 1..${ShakeDetector.SHAKES}" }
        return listOf(70L to 140, 110L to 200, 160L to 255)[n - 1]
    }
    val LANDING_TIMINGS = longArrayOf(0, 90, 60, 90, 60, 260)
    val LANDING_AMPLITUDES = intArrayOf(0, 255, 0, 220, 0, 255)
}
