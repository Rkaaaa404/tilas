package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EvidenceGateTest {
    private val target = GeoPoint(-7.2458, 112.7378)
    private val radius = 60.0
    private val now = 100_000L
    /** A point [m] metres north of the target. */
    private fun north(m: Double) = GeoPoint(target.lat + m / 111_195.0, target.lon)
    private fun fix(m: Double, accuracy: Double = 10.0, age: Long = 1_000, mock: Boolean = false) =
        PositionFix(north(m), accuracy, now - age, mock)

    @Test fun freshAccurateFixInsideRadiusIsAllowed() {
        val s = EvidenceGate.check(fix(20.0), target, radius, now)
        assertTrue(s.allowed)
        assertEquals(20.0, s.distanceM!!, 0.5)
    }

    @Test fun driftAllowanceIsTheFixAccuracy() {
        assertTrue(EvidenceGate.check(fix(69.0, accuracy = 10.0), target, radius, now).allowed)
        assertFalse(EvidenceGate.check(fix(71.0, accuracy = 10.0), target, radius, now).allowed)
    }

    @Test fun farAwaySaysHowFarToWalkBack() {
        val s = EvidenceGate.check(fix(180.0), target, radius, now)
        assertFalse(s.allowed)
        assertEquals(120.0, s.distanceM!! - radius, 1.0)
        assertTrue(s.message, "120 m" in s.message)
    }

    @Test fun noFixStaleFixOrFutureFixIsRefused() {
        assertFalse(EvidenceGate.check(null, target, radius, now).allowed)
        assertFalse(EvidenceGate.check(fix(5.0, age = EvidenceGate.MAX_AGE_MS + 1), target, radius, now).allowed)
        assertFalse(EvidenceGate.check(fix(5.0, age = -1), target, radius, now).allowed)
    }

    @Test fun inaccurateFixIsRefused() {
        assertFalse(EvidenceGate.check(fix(5.0, accuracy = 26.0), target, radius, now).allowed)
        assertFalse(EvidenceGate.check(fix(5.0, accuracy = Double.NaN), target, radius, now).allowed)
        assertFalse(EvidenceGate.check(fix(5.0, accuracy = 0.0), target, radius, now).allowed)
    }

    @Test fun mockFixOnlyWithAllowMock() {
        assertFalse(EvidenceGate.check(fix(5.0, mock = true), target, radius, now).allowed)
        assertTrue(EvidenceGate.check(fix(5.0, mock = true), target, radius, now, allowMock = true).allowed)
    }
}
