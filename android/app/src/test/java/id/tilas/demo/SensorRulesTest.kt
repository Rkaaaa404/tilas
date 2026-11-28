package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class SensorRulesTest {
    private val center = GeoPoint(-7.25, 112.75)
    private fun fix(ms: Long, accuracy: Double = 8.0, outside: Boolean = false, mock: Boolean = false) =
        PositionFix(if (outside) GeoPoint(-7.251, 112.75) else center, accuracy, ms, mock)
    @Test fun outsideInsideOutsideUnlocksOnlyOnce() {
        val gate = ArrivalGate(center)
        assertFalse(gate.update(fix(1000, outside = true), 1000).unlocked)
        assertFalse(gate.update(fix(2000), 2000).unlocked)
        assertTrue(gate.update(fix(3000), 3000).unlocked)
        assertTrue(gate.update(fix(4000, outside = true), 4000).unlocked)
    }
    @Test fun poorAccuracyResetsConsecutiveFixes() {
        val gate = ArrivalGate(center)
        gate.update(fix(1000), 1000)
        assertEquals(0, gate.update(fix(2000, accuracy = 80.0), 2000).count)
        assertFalse(gate.update(fix(3000), 3000).unlocked)
        assertTrue(gate.update(fix(4000), 4000).unlocked)
    }
    @Test fun staleFutureAndDuplicatePositionsCannotUnlock() {
        val gate = ArrivalGate(center)
        assertFalse(gate.update(fix(1000), 12000).unlocked)
        assertFalse(gate.update(fix(15000), 14000).unlocked)
        assertFalse(gate.update(fix(15000), 15000).unlocked)
        assertEquals(0, gate.update(fix(15000), 15000).count)
        assertFalse(gate.update(fix(16000), 16000).unlocked)
    }
    @Test fun longGapBreaksConsecutiveRequirement() {
        val gate = ArrivalGate(center)
        gate.update(fix(1000), 1000)
        assertFalse(gate.update(fix(8000), 8000).unlocked)
    }
    @Test fun mockOnlyAllowedInExplicitDemo() {
        val live = ArrivalGate(center)
        live.update(fix(1000, mock = true), 1000)
        assertFalse(live.update(fix(2000, mock = true), 2000).unlocked)
        val demo = ArrivalGate(center, allowMock = true)
        demo.update(fix(1000, mock = true), 1000)
        assertTrue(demo.update(fix(2000, mock = true), 2000).unlocked)
    }
    @Test fun invalidAccuracyIsRejected() {
        for (accuracy in listOf(Double.NaN, Double.POSITIVE_INFINITY, -1.0, 0.0)) {
            val gate = ArrivalGate(center)
            gate.update(fix(1000, accuracy), 1000)
            assertFalse(gate.update(fix(2000, accuracy), 2000).unlocked)
        }
    }
    @Test fun accuracyWorseThanSmallRadiusCannotUnlock() {
        val gate = ArrivalGate(center, radiusM = 10.0)
        gate.update(fix(1000, accuracy = 20.0), 1000)
        assertFalse(gate.update(fix(2000, accuracy = 20.0), 2000).unlocked)
    }
    @Test fun linearSensorRequiresThreePeaksWithoutGravity() {
        val detector = ShakeDetector(linearSensor = true); detector.arm()
        for (i in 0..2) {
            detector.sample(0f, 0f, 0f, 950L + i * 250)
            assertEquals(i == 2, detector.sample(18f, 0f, 0f, 1000L + i * 250))
        }
        assertFalse(detector.sample(18f, 0f, 0f, 2000))
    }
    private fun peak(d: ShakeDetector, t: Long): Boolean {
        d.sample(0f, 0f, 9.8f, t - 50)
        return d.sample(24f, 0f, 0f, t)
    }
    @Test fun walkingAndSingleImpactNeverRoll() {
        val d = ShakeDetector(); d.arm()
        repeat(100) { assertFalse(d.sample(0f, 0f, 12f, it * 50L)) }
        assertFalse(peak(d, 6000))
        assertFalse(peak(d, 8000))
    }
    @Test fun threeSpacedPeaksYieldExactlyOneEvent() {
        val d = ShakeDetector(); d.arm()
        assertFalse(peak(d, 1000)); assertFalse(peak(d, 1250)); assertTrue(peak(d, 1500))
        repeat(10) { assertFalse(peak(d, 1800 + it * 250L)) }
    }
    @Test fun sustainedOrTooFastPeaksAreNotShake() {
        val d = ShakeDetector(); d.arm()
        repeat(10) { assertFalse(d.sample(24f, 0f, 0f, 1000 + it * 200L)) }
        d.arm()
        assertFalse(peak(d, 1000)); assertFalse(peak(d, 1050)); assertFalse(peak(d, 1100))
    }
    @Test fun inactiveSensorCannotRollAndRearmClearsPeaks() {
        val d = ShakeDetector()
        repeat(3) { assertFalse(peak(d, it * 250L)) }
        d.arm(); peak(d, 1000); peak(d, 1250); d.disarm()
        assertFalse(peak(d, 1500)); d.arm()
        assertFalse(peak(d, 1750))
    }
    @Test fun aliasesNormalizeButAmbiguityIsRetained() {
        assertEquals("tugu pahlawan", AliasMatcher.normalize(" MONUMEN Tugu-Pahlawan! "))
        val aliases = mapOf("a" to listOf("Tugu Pahlawan"), "b" to listOf("Monumen Tugu Pahlawan"))
        assertEquals(listOf("a", "b"), AliasMatcher.match("TUGU PAHLAWAN", aliases))
        assertTrue(AliasMatcher.match("Tidak dikenal", aliases).isEmpty())
    }
    @Test fun entireRadiusMustFitSurveyBoundary() {
        // Synthetic rectangle, never a claimed city boundary.
        val ring = listOf(GeoPoint(-7.26,112.74), GeoPoint(-7.26,112.76), GeoPoint(-7.24,112.76), GeoPoint(-7.24,112.74), GeoPoint(-7.26,112.74))
        assertTrue(SurveyBoundary.coversRadius(center, 50.0, ring))
        assertFalse(SurveyBoundary.coversRadius(GeoPoint(-7.2401,112.75), 50.0, ring))
        assertFalse(SurveyBoundary.coversRadius(GeoPoint(-7.20,112.75), 50.0, ring))
        assertFalse(SurveyBoundary.contains(center, ring.dropLast(1)))
    }
}
