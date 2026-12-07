package id.tilas.demo

import kotlin.math.abs
import kotlin.math.atan2

enum class PhotoTier { REJECT, STANDARD, SHARP }

/** On-device photo check. A heuristic for feedback and a +1 bonus, not anti-cheat (the server cannot see the photo). */
data class PhotoVerdict(val tier: PhotoTier, val reasons: List<String>, val signalMatched: Boolean) {
    val diceBonus get() = if (tier == PhotoTier.SHARP && signalMatched) 1 else 0
}

object PhotoCheck {
    const val TOO_DARK = "Terlalu gelap"
    const val TOO_BRIGHT = "Terlalu terang"
    const val BLURRY = "Buram atau goyang"

    const val MIN_BRIGHTNESS = 45.0
    const val MAX_BRIGHTNESS = 225.0
    /** Laplacian variance on a ~640 px grayscale image. */
    const val MIN_SHARPNESS = 40.0
    const val SHARP_SHARPNESS = 250.0
    /** Sobel magnitude counted as an edge. */
    const val EDGE_MAGNITUDE = 120
    const val PILAR_VERTICAL_SHARE = 0.5
    /** Sosok (path id "tepian"): a whole structure in frame shows upright and level edges, each at least this share. */
    const val SOSOK_MIN_AXIS_SHARE = 0.15
    const val ARUS_MAX_BIN_SHARE = 0.3
    const val MIN_EDGE_DENSITY = 0.02
    const val AKSARA_MIN_CHARS = 3
    private const val BINS = 8

    /** [gray] is row-major 0..255, [ocrText] only matters for the aksara path. */
    fun analyze(gray: IntArray, width: Int, height: Int, path: String, ocrText: String? = null): PhotoVerdict {
        require(path in GameRules.PATHS) { "Jalur tidak dikenal: $path" }
        require(width >= 3 && height >= 3 && gray.size == width * height)
        val brightness = gray.average()
        var lapSum = 0.0; var lapSq = 0.0; var interior = 0
        var edges = 0; var vertical = 0; var horizontal = 0
        val bins = IntArray(BINS)
        for (y in 1 until height - 1) for (x in 1 until width - 1) {
            val i = y * width + x
            val lap = 4 * gray[i] - gray[i - 1] - gray[i + 1] - gray[i - width] - gray[i + width]
            lapSum += lap; lapSq += lap.toDouble() * lap; interior++
            val gx = (gray[i - width + 1] + 2 * gray[i + 1] + gray[i + width + 1]) - (gray[i - width - 1] + 2 * gray[i - 1] + gray[i + width - 1])
            val gy = (gray[i + width - 1] + 2 * gray[i + width] + gray[i + width + 1]) - (gray[i - width - 1] + 2 * gray[i - width] + gray[i - width + 1])
            if (abs(gx) + abs(gy) < EDGE_MAGNITUDE) continue
            edges++
            if (abs(gx) > 2 * abs(gy)) vertical++
            if (abs(gy) > 2 * abs(gx)) horizontal++
            // Gradient direction folded to 0..180 degrees.
            var deg = Math.toDegrees(atan2(gy.toDouble(), gx.toDouble()))
            if (deg < 0) deg += 180.0
            bins[(deg / (180.0 / BINS)).toInt().coerceAtMost(BINS - 1)]++
        }
        val mean = lapSum / interior
        val sharpness = lapSq / interior - mean * mean
        val reasons = buildList {
            if (brightness < MIN_BRIGHTNESS) add(TOO_DARK)
            if (brightness > MAX_BRIGHTNESS) add(TOO_BRIGHT)
            if (sharpness < MIN_SHARPNESS) add(BLURRY)
        }
        val tier = when {
            reasons.isNotEmpty() -> PhotoTier.REJECT
            sharpness >= SHARP_SHARPNESS -> PhotoTier.SHARP
            else -> PhotoTier.STANDARD
        }
        val enoughEdges = edges >= MIN_EDGE_DENSITY * interior
        val maxShare = if (edges == 0) 0.0 else bins.max().toDouble() / edges
        val matched = when (path) {
            "aksara" -> (ocrText ?: "").count { it.isLetterOrDigit() } >= AKSARA_MIN_CHARS
            "pilar" -> enoughEdges && vertical >= PILAR_VERTICAL_SHARE * edges
            "tepian" -> enoughEdges && vertical >= SOSOK_MIN_AXIS_SHARE * edges && horizontal >= SOSOK_MIN_AXIS_SHARE * edges
            else -> enoughEdges && maxShare <= ARUS_MAX_BIN_SHARE
        }
        return PhotoVerdict(tier, reasons, matched)
    }
}
