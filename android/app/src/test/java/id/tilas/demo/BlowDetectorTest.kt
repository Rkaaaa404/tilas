package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class BlowDetectorTest {
    @Test fun silenceKeepsProgressAtZero() {
        val d = BlowDetector()
        repeat(250) { d.sample(-60f) } // 5 s at 20 ms/frame
        assertEquals(0f, d.progress, 0.0001f)
        assertFalse(d.done)
        assertEquals(0f, d.level, 0.0001f)
    }

    @Test fun sustainedBlowAfterCalibrationCompletes() {
        val d = BlowDetector()
        repeat(15) { d.sample(-60f) }
        repeat(70) { d.sample(-6f) } // 1.4 s
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
        // Further input after done changes nothing.
        val levelAtDone = d.level
        repeat(50) { d.sample(-90f) }
        d.gust()
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
        assertEquals(levelAtDone, d.level, 0.0001f)
    }

    @Test fun speechLikeInputNeverCompletesAndStaysLow() {
        val d = BlowDetector()
        repeat(15) { d.sample(-60f) }
        var peak = 0f
        repeat(20) {
            repeat(10) { peak = maxOf(peak, d.sample(-20f)) }
            repeat(8) { peak = maxOf(peak, d.sample(-55f)) }
        }
        assertFalse(d.done)
        assertTrue("Expected peak progress < 0.2, got $peak", peak < 0.2f)
        assertTrue("Expected final progress < 0.2, got ${d.progress}", d.progress < 0.2f)
    }

    @Test fun singleLoudFrameBetweenSilencesGivesZero() {
        val d = BlowDetector()
        repeat(20) { d.sample(-60f) }
        assertEquals(0f, d.sample(0f), 0.0001f)
        repeat(20) { assertEquals(0f, d.sample(-60f), 0.0001f) }
        assertFalse(d.done)
    }

    @Test fun noisyFloorClampsThresholdAndCompletesOnStrongBlow() {
        val d = BlowDetector()
        repeat(15) { d.sample(-25f) } // floor -25 -> threshold clamped to -16
        repeat(60) { d.sample(-20f) }
        assertEquals(0f, d.progress, 0.0001f)
        assertFalse(d.done)
        repeat(100) { d.sample(-4f) } // 2 s
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
    }

    @Test fun fourGustTapsCompleteEvenWithSilentFramesBetween() {
        val d = BlowDetector()
        repeat(3) {
            d.gust()
            repeat(30) { d.sample(-90f) }
            assertFalse(d.done)
        }
        d.gust()
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
    }

    @Test fun blowDecaysToZeroWithinOneSecondOfSilence() {
        val d = BlowDetector()
        repeat(15) { d.sample(-60f) }
        while (d.progress < 0.5f) d.sample(-6f)
        assertTrue(d.progress >= 0.5f)
        assertFalse(d.done)
        repeat(50) { d.sample(-60f) } // 1 s
        assertEquals(0f, d.progress, 0.0001f)
        assertEquals(0f, d.level, 0.0001f)
    }

    @Test fun calibratingWhileAlreadyBlowingStillCompletesAndDoesNotPreCountSustain() {
        val d = BlowDetector()
        repeat(15) { d.sample(-5f) } // floor -5 -> threshold clamped to -16
        // Calibration frames must not count toward the 8-frame sustain requirement.
        repeat(7) { d.sample(-5f) }
        assertEquals(0f, d.progress, 0.0001f)
        repeat(93) { d.sample(-5f) } // 100 frames (2 s) total after calibration
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
    }

    @Test fun easierThanBeforeStrongBlowFillsInAboutOneSecond() {
        val d = BlowDetector()
        repeat(15) { d.sample(-60f) }
        repeat(40) { d.sample(-6f) } // 0.8 s
        assertFalse(d.done)
        repeat(20) { d.sample(-6f) } // 1.2 s total
        assertTrue(d.done)
        assertEquals(1f, d.progress, 0.0001f)
    }
}
