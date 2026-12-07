package id.tilas.demo

/**
 * On-device photo check: the photo must be bright enough, not glaring and not blurry, otherwise the player retakes it.
 * It only gates the evidence and never touches the dice. Not anti-cheat: the phone cannot tell what the photo shows.
 */
data class PhotoVerdict(val reasons: List<String>) {
    val usable get() = reasons.isEmpty()
}

object PhotoCheck {
    const val TOO_DARK = "Terlalu gelap"
    const val TOO_BRIGHT = "Terlalu terang"
    const val BLURRY = "Buram atau goyang"

    /** Mean gray 0..255. */
    const val MIN_BRIGHTNESS = 45.0
    const val MAX_BRIGHTNESS = 225.0
    /** Laplacian variance on a ~640 px grayscale image. */
    const val MIN_SHARPNESS = 40.0

    /** [gray] is row-major 0..255. */
    fun analyze(gray: IntArray, width: Int, height: Int): PhotoVerdict {
        require(width >= 3 && height >= 3 && gray.size == width * height)
        val brightness = gray.average()
        var lapSum = 0.0; var lapSq = 0.0; var interior = 0
        for (y in 1 until height - 1) for (x in 1 until width - 1) {
            val i = y * width + x
            val lap = 4 * gray[i] - gray[i - 1] - gray[i + 1] - gray[i - width] - gray[i + width]
            lapSum += lap; lapSq += lap.toDouble() * lap; interior++
        }
        val mean = lapSum / interior
        val sharpness = lapSq / interior - mean * mean
        return PhotoVerdict(buildList {
            if (brightness < MIN_BRIGHTNESS) add(TOO_DARK)
            if (brightness > MAX_BRIGHTNESS) add(TOO_BRIGHT)
            if (sharpness < MIN_SHARPNESS) add(BLURRY)
        })
    }
}
