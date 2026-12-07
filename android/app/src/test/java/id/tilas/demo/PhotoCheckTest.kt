package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot

class PhotoCheckTest {
    private val w = 320
    private val h = 240
    private fun image(f: (Int, Int) -> Int) = IntArray(w * h) { f(it % w, it / w) }
    private val verticalStripes = image { x, _ -> if ((x / 8) % 2 == 0) 40 else 200 }
    private val horizontalStripes = image { _, y -> if ((y / 8) % 2 == 0) 40 else 200 }
    private val rings = image { x, y -> if ((hypot(x - w / 2.0, y - h / 2.0) / 10).toInt() % 2 == 0) 50 else 190 }

    @Test fun darkPhotoIsRejected() {
        val v = PhotoCheck.analyze(image { x, _ -> if ((x / 8) % 2 == 0) 5 else 30 }, w, h, "pilar")
        assertEquals(PhotoTier.REJECT, v.tier)
        assertTrue(v.reasons.contains(PhotoCheck.TOO_DARK))
    }

    @Test fun flatPhotoIsRejectedAsBlurry() {
        val v = PhotoCheck.analyze(image { _, _ -> 128 }, w, h, "pilar")
        assertEquals(PhotoTier.REJECT, v.tier)
        assertTrue(v.reasons.contains(PhotoCheck.BLURRY))
    }

    @Test fun softGradientIsStandardNotSharp() {
        val v = PhotoCheck.analyze(image { x, y -> 60 + (x + y) * 120 / (w + h) + if ((x / 40) % 2 == 0) 6 else 0 }, w, h, "arus")
        assertNotEquals(PhotoTier.SHARP, v.tier)
    }

    @Test fun verticalEdgesMatchPilarOnly() {
        assertEquals(PhotoTier.SHARP, PhotoCheck.analyze(verticalStripes, w, h, "pilar").tier)
        assertTrue(PhotoCheck.analyze(verticalStripes, w, h, "pilar").signalMatched)
        assertFalse(PhotoCheck.analyze(rings, w, h, "pilar").signalMatched)
    }

    /** A whole building in frame: walls and columns (vertical edges) plus roof, floors and steps (horizontal edges). */
    private val facade = image { x, y -> if (((x / 16) % 2 == 0) xor ((y / 16) % 2 == 0)) 40 else 200 }

    @Test fun uprightAndLevelEdgesTogetherMatchSosok() {
        assertTrue(PhotoCheck.analyze(facade, w, h, "tepian").signalMatched)
        assertFalse(PhotoCheck.analyze(horizontalStripes, w, h, "tepian").signalMatched)
        assertFalse(PhotoCheck.analyze(verticalStripes, w, h, "tepian").signalMatched)
        assertFalse(PhotoCheck.analyze(rings, w, h, "tepian").signalMatched)
    }

    @Test fun spreadEdgeDirectionsMatchArus() {
        assertTrue(PhotoCheck.analyze(rings, w, h, "arus").signalMatched)
        assertFalse(PhotoCheck.analyze(horizontalStripes, w, h, "arus").signalMatched)
    }

    @Test fun aksaraNeedsThreeRecognisedCharacters() {
        assertFalse(PhotoCheck.analyze(verticalStripes, w, h, "aksara", ocrText = "a.").signalMatched)
        assertTrue(PhotoCheck.analyze(verticalStripes, w, h, "aksara", ocrText = "JL. 10").signalMatched)
    }

    @Test fun bonusOnlyForSharpAndMatched() {
        assertEquals(1, PhotoCheck.analyze(verticalStripes, w, h, "pilar").diceBonus)
        assertEquals(0, PhotoCheck.analyze(horizontalStripes, w, h, "pilar").diceBonus)
        assertEquals(0, PhotoCheck.analyze(image { _, _ -> 128 }, w, h, "pilar").diceBonus)
    }

    @Test(expected = IllegalArgumentException::class) fun unknownPathRejected() { PhotoCheck.analyze(verticalStripes, w, h, "miring") }
}
