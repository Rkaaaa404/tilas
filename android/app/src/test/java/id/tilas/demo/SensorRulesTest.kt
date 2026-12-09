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
    // Shakes: each one is a separate burst; the count only moves on after the phone has been calm for a moment.
    private fun jolt(d: ShakeDetector, t: Long): Int {
        for (k in 5 downTo 1) d.sample(0f, 0f, 9.8f, t - k * 50L)
        return d.sample(24f, 0f, 9.8f, t)
    }
    private fun settle(d: ShakeDetector, startMs: Long) {
        for (t in startMs..startMs + 300L step 50L) d.sample(0f, 0f, 0f, t)
    }
    @Test fun linearSensorCountsThreeSeparateShakesThenStops() {
        val d = ShakeDetector(linearSensor = true); d.arm(); settle(d, 650)
        assertEquals(1, d.sample(18f, 0f, 0f, 1000))
        assertEquals(2, d.sample(18f, 0f, 0f, 1600))
        assertEquals(3, d.sample(18f, 0f, 0f, 2200))
        assertEquals(0, d.sample(18f, 0f, 0f, 2800))
    }
    @Test fun gravityIsRemovedBeforeCounting() {
        val d = ShakeDetector(); d.arm()
        d.sample(0f, 0f, 9.8f, 0)
        assertEquals(1, jolt(d, 1000)); assertEquals(2, jolt(d, 1600)); assertEquals(3, jolt(d, 2200))
    }
    @Test fun continuousShakingIsOneShake() {
        val d = ShakeDetector(linearSensor = true); d.arm(); settle(d, 600)
        val counts = (0 until 12).map { i -> d.sample(10f, 0f, 0f, 1000 + i * 120L - 60); d.sample(20f, 0f, 0f, 1000 + i * 120L) }
        assertEquals(listOf(1) + List(11) { 0 }, counts)
    }
    @Test fun nextShakeNeedsACalmGap() {
        val d = ShakeDetector(linearSensor = true); d.arm(); settle(d, 650)
        assertEquals(1, d.sample(18f, 0f, 0f, 1000))
        assertEquals(0, d.sample(18f, 0f, 0f, 1200))
        assertEquals(2, d.sample(18f, 0f, 0f, 1700))
    }
    @Test fun walkingNeverCounts() {
        val d = ShakeDetector(); d.arm()
        repeat(100) { assertEquals(0, d.sample(0f, 0f, 12f, it * 50L)) }
    }
    @Test fun disarmedSensorIgnoresShakesAndArmResetsCount() {
        val d = ShakeDetector(linearSensor = true)
        assertEquals(0, d.sample(18f, 0f, 0f, 1000))
        d.arm(); settle(d, 1650); d.sample(18f, 0f, 0f, 2000); d.disarm()
        assertEquals(0, d.sample(18f, 0f, 0f, 3000))
        d.arm(); settle(d, 3650); assertEquals(1, d.sample(18f, 0f, 0f, 4000))
    }
    @Test fun motionRightAfterArmingWaitsForCalm() {
        val d = ShakeDetector(linearSensor = true); d.arm()
        for (t in 0L..200L step 50L) assertEquals(0, d.sample(18f, 0f, 0f, t))
        assertEquals(0, d.count)
        for (t in 250L..550L step 50L) assertEquals(0, d.sample(0f, 0f, 0f, t))
        assertEquals(1, d.sample(18f, 0f, 0f, 600L))
        assertEquals(1, d.count)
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
