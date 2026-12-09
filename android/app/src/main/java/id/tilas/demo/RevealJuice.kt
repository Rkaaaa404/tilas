package id.tilas.demo

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Pure curves for the postcard reveal stamp-slam feedback (shake, dust puffs, shine sweep, Emas glitter). */
object RevealJuice {
    const val DUST_COUNT = 10
    const val SHAKE_MS = 250L
    const val DUST_MS = 500L
    const val SWEEP_MS = 450L

    /** Decaying screen-shake offset in dp; zero outside [0, 250) ms and bounded by 2.16 dp. */
    fun shake(elapsedMs: Long): Pair<Float, Float> {
        if (elapsedMs < 0L || elapsedMs >= SHAKE_MS) return 0f to 0f
        val trauma = (0.3f * (1f - elapsedMs / 250f)).coerceAtLeast(0f)
        val mag = 24f * trauma * trauma
        val dx = sin(elapsedMs * 0.9)
        val dy = cos(elapsedMs * 1.3)
        val scale = mag / hypot(dx, dy).coerceAtLeast(1.0).toFloat()
        return (dx.toFloat() * scale) to (dy.toFloat() * scale)
    }

    /** Number of diagonal shine sweeps across the card face for tier 0 (Perunggu), 1 (Perak), 2 (Emas). */
    fun sweeps(tier: Int): Int = if (tier <= 0) 1 else 2

    /** Duration of the Emas glitter burst in ms (0 for Perunggu and Perak). */
    fun glitterMs(tier: Int): Int = if (tier >= 2) 1400 else 0

    /** Shine band centre as a fraction of card width (-0.3 to 1.3) with smoothstep ease-in-out. */
    fun sweepX(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        val eased = p * p * (3f - 2f * p)
        return -0.3f + 1.6f * eased
    }

    /** Radial dust puff (xDp, yDp, alpha) for puff [i] in 0 until [DUST_COUNT] over progress 0..1. */
    fun dust(i: Int, progress: Float): Triple<Float, Float, Float> {
        val p = progress.coerceIn(0f, 1f)
        val eased = 1f - (1f - p) * (1f - p)
        val radiusScale = 0.75f + 0.25f * (((i * 7) % 5) / 4f)
        val dist = 46f * radiusScale * eased
        val jitter = (((i * 13) % 7) - 3) * 0.06
        val angle = 2.0 * PI * i / DUST_COUNT + jitter
        return Triple((cos(angle) * dist).toFloat(), (sin(angle) * dist).toFloat(), 1f - p)
    }
}
