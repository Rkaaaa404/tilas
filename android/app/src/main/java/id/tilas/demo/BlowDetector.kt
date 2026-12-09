package id.tilas.demo

import kotlin.math.min

/**
 * Pure Tiup Halimun detector over 20 ms microphone RMS dBFS frames (≤ 0, silence ≈ -90) plus tap gusts.
 * Calibrates the ambient floor over the first 15 frames (300 ms; threshold = floor + 10 dB clamped to [-32, -16] dBFS),
 * requires 8 consecutive frames above threshold (160 ms) to reject claps and speech syllables, and fills in ~960 ms
 * of strong blowing.
 */
class BlowDetector {
    private var calibCount = 0
    private var calibSum = 0f
    private var threshold = MIN_THRESHOLD_DB
    private var consecutive = 0
    private var blow = 0f
    private var gusts = 0f

    var progress: Float = 0f
        private set
    var done: Boolean = false
        private set
    var level: Float = 0f
        private set

    fun sample(db: Float): Float {
        if (done || !db.isFinite()) return progress
        if (calibCount < CALIBRATION_FRAMES) {
            calibSum += db
            calibCount++
            if (calibCount == CALIBRATION_FRAMES) {
                threshold = (calibSum / CALIBRATION_FRAMES + FLOOR_MARGIN_DB).coerceIn(MIN_THRESHOLD_DB, MAX_THRESHOLD_DB)
            }
            level = 0f
            return progress
        }
        if (db >= threshold) {
            consecutive++
            if (consecutive >= SUSTAIN_FRAMES) {
                level = ((db - threshold) / LEVEL_SPAN_DB).coerceIn(0f, 1f)
                blow += (FRAME_MS / FILL_MS) * (0.6f + 0.4f * level)
            } else {
                level = 0f
            }
        } else {
            consecutive = 0
            level = 0f
            blow = (blow - FRAME_MS / DECAY_MS).coerceAtLeast(0f)
        }
        return updateProgress()
    }

    fun gust(): Float {
        if (done) return progress
        gusts += GUST_STEP
        return updateProgress()
    }

    private fun updateProgress(): Float {
        progress = min(1f, blow + gusts)
        if (progress >= 1f) {
            progress = 1f
            done = true
        }
        return progress
    }

    companion object {
        private const val CALIBRATION_FRAMES = 15
        private const val SUSTAIN_FRAMES = 8
        private const val FRAME_MS = 20f
        private const val FILL_MS = 960f
        private const val DECAY_MS = 1500f
        private const val FLOOR_MARGIN_DB = 10f
        private const val MIN_THRESHOLD_DB = -32f
        private const val MAX_THRESHOLD_DB = -16f
        private const val LEVEL_SPAN_DB = 15f
        private const val GUST_STEP = 0.25f
    }
}
