package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class ShakeHapticsTest {
    @Test fun eachShakeIsFeltMoreThanTheLast() {
        val pulses = (1..ShakeDetector.SHAKES).map { ShakeHaptics.pulse(it) }
        pulses.zipWithNext().forEach { (a, b) -> assertTrue(b.first > a.first && b.second > a.second) }
        // Pulses under ~60 ms at low amplitude were not felt on the test phone.
        assertTrue(pulses.first().first >= 60 && pulses.first().second >= 120)
        assertEquals(255, pulses.last().second)
    }
    @Test fun landingBurstIsTheStrongestAndWellFormed() {
        assertEquals(ShakeHaptics.LANDING_TIMINGS.size, ShakeHaptics.LANDING_AMPLITUDES.size)
        assertTrue(ShakeHaptics.LANDING_TIMINGS.sum() > ShakeHaptics.pulse(ShakeDetector.SHAKES).first)
    }
}
