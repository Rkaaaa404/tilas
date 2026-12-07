package id.tilas.demo

import kotlin.math.PI
import kotlin.math.sin

data class EnvelopePose(
    val scale: Float,
    val riseDp: Float,
    val rotationDeg: Float,
    val squashY: Float,
    val alpha: Float,
    val frame: Int,
    val sparks: Float,
)

/** Pure pose curves for the "Terima surat" envelope delivery timeline (progress 0..1). */
object EnvelopeMotion {
    private const val DELIVERY_START = 0.30f
    private const val DELIVERY_END = 0.70f
    private const val SQUASH_END = 0.76f
    private const val FLAP_OPEN = 0.74f
    private const val LETTER_OUT = 0.80f
    private const val FLAP_POP_END = 0.86f
    private const val SPARKS_END = 0.92f
    private const val OVERSHOOT = 1.4f

    fun at(progress: Float): EnvelopePose {
        val p = progress.coerceIn(0f, 1f)
        val t = ((p - DELIVERY_START) / (DELIVERY_END - DELIVERY_START)).coerceIn(0f, 1f)

        val baseScale = when {
            t <= 0f -> 0.45f
            t >= 1f -> 1f
            else -> 0.45f + 0.55f * easeOutBack(t)
        }
        val flapPop = if (p > LETTER_OUT && p < FLAP_POP_END) {
            val u = (p - LETTER_OUT) / (FLAP_POP_END - LETTER_OUT)
            0.06f * sin(u * PI).toFloat()
        } else {
            0f
        }
        val scale = baseScale + flapPop

        val riseDp = when {
            t <= 0f -> 0f
            t >= 1f -> 45f
            else -> 45f * easeOutCubic(t) + (sin(t * PI) * 10.0).toFloat()
        }

        val rotationDeg = when {
            t <= 0f -> -8f
            t >= 1f -> 0f
            else -> -8f + 8f * easeOutCubic(t)
        }

        val alpha = (t * 5f).coerceIn(0f, 1f)

        val squashY = if (p > DELIVERY_END && p < SQUASH_END) {
            val u = (p - DELIVERY_END) / (SQUASH_END - DELIVERY_END)
            when {
                u < 1f / 3f -> lerp(1f, 0.90f, smoothstep(u * 3f))
                u < 2f / 3f -> lerp(0.90f, 1.05f, smoothstep((u - 1f / 3f) * 3f))
                else -> lerp(1.05f, 1f, smoothstep((u - 2f / 3f) * 3f))
            }
        } else {
            1f
        }

        val frame = when {
            p < FLAP_OPEN -> 0
            p < LETTER_OUT -> 1
            else -> 2
        }

        val sparks = ((p - LETTER_OUT) / (SPARKS_END - LETTER_OUT)).coerceIn(0f, 1f)

        return EnvelopePose(
            scale = scale,
            riseDp = riseDp,
            rotationDeg = rotationDeg,
            squashY = squashY,
            alpha = alpha,
            frame = frame,
            sparks = sparks,
        )
    }

    private fun easeOutCubic(t: Float): Float {
        val inv = 1f - t
        return 1f - inv * inv * inv
    }

    private fun easeOutBack(t: Float): Float {
        val c3 = OVERSHOOT + 1f
        val u = t - 1f
        return 1f + c3 * u * u * u + OVERSHOOT * u * u
    }

    private fun smoothstep(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return c * c * (3f - 2f * c)
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
}
