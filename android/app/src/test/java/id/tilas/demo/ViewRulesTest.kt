package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos

class ViewRulesTest {
    private val target = GeoPoint(-7.2458, 112.7378)
    private val radius = 50.0
    private val now = 100_000L

    /** A point [m] metres north of the target (negative = south). */
    private fun north(m: Double) = GeoPoint(target.lat + m / 111_195.0, target.lon)

    /** A point [m] metres east of the target. */
    private fun east(m: Double) = GeoPoint(target.lat, target.lon + m / (111_195.0 * cos(Math.toRadians(target.lat))))

    private fun fix(point: GeoPoint, accuracy: Double = 8.0, age: Long = 1_000L, mock: Boolean = false) =
        PositionFix(point, accuracy, now - age, mock)

    @Test fun bearingCardinalsAndSurabayaLandmarks() {
        val origin = GeoPoint(0.0, 0.0)
        assertEquals(90.0, Bearing.initial(origin, GeoPoint(0.0, 1.0)), 0.01)
        assertEquals(0.0, Bearing.initial(origin, GeoPoint(1.0, 0.0)), 0.01)
        assertEquals(270.0, Bearing.initial(origin, GeoPoint(0.0, -1.0)), 0.01)
        assertEquals(180.0, Bearing.initial(origin, GeoPoint(-1.0, 0.0)), 0.01)

        val tuguPahlawan = GeoPoint(-7.245859, 112.737821)
        val kantorGubernur = GeoPoint(-7.245879, 112.739666)
        val b = Bearing.initial(tuguPahlawan, kantorGubernur)
        assertTrue("Expected bearing in 85..95, got $b", b in 85.0..95.0)

        for (p in listOf(GeoPoint(0.0, 1.0), GeoPoint(1.0, 0.0), GeoPoint(0.0, -1.0), GeoPoint(-1.0, 0.0), kantorGubernur)) {
            val deg = Bearing.initial(origin, p)
            assertTrue("Expected [0, 360), got $deg", deg >= 0.0 && deg < 360.0)
        }
    }

    @Test fun signedAndAngularDiffWrapAcrossNorth() {
        assertEquals(20.0, Bearing.angularDiff(10.0, 350.0), 1e-9)
        assertEquals(20.0, Bearing.angularDiff(350.0, 10.0), 1e-9)
        assertEquals(20.0, Bearing.signedDiff(10.0, 350.0), 1e-9)
        assertEquals(-20.0, Bearing.signedDiff(350.0, 10.0), 1e-9)
        assertEquals(180.0, Bearing.angularDiff(0.0, 180.0), 1e-9)
    }

    @Test fun sectorBoundariesAndGeoPoints() {
        assertEquals(0, ViewSector.of(0.0))
        assertEquals(0, ViewSector.of(22.4))
        assertEquals(1, ViewSector.of(22.5))
        assertEquals(1, ViewSector.of(67.4))
        assertEquals(4, ViewSector.of(180.0))
        assertEquals(7, ViewSector.of(337.4))
        assertEquals(0, ViewSector.of(337.5))
        assertEquals(0, ViewSector.of(359.9))
        assertEquals(0, ViewSector.of(-10.0))
        assertEquals(0, ViewSector.of(720.0))

        assertEquals(0, ViewSector.of(target, north(30.0)))
        assertEquals(4, ViewSector.of(target, north(-30.0)))
        assertEquals(2, ViewSector.of(target, east(30.0)))
    }

    @Test fun headingCheckToleranceAndCircularSmoothing() {
        assertTrue(HeadingCheck.facing(10.0, 350.0))
        assertFalse(HeadingCheck.facing(30.0, 350.0))
        assertTrue(HeadingCheck.facing(25.0, 0.0))
        assertEquals(10.0, HeadingCheck.smooth(null, 370.0), 1e-9)
        assertEquals(0.0, HeadingCheck.smooth(355.0, 5.0, 0.5), 0.001)
    }

    @Test fun viewGateAllowedSouthAndRingEdge() {
        val south = ViewGate.check(fix(north(-40.0), accuracy = 8.0), target, radius, now)
        assertTrue(south.allowed)
        assertEquals(4, south.sector)
        assertTrue(south.message, "Selatan" in south.message)
        assertEquals(40.0, south.distanceM!!, 0.5)

        val edge = ViewGate.check(fix(north(130.0), accuracy = 10.0), target, radius, now)
        assertTrue(edge.allowed)
        assertEquals(0, edge.sector)
    }

    @Test fun viewGateTooFarAndTooClose() {
        val far = ViewGate.check(fix(north(140.0), accuracy = 10.0), target, radius, now)
        assertFalse(far.allowed)
        assertNull(far.sector)
        assertTrue(far.message, "15 m" in far.message)
        assertEquals(140.0, far.distanceM!!, 0.5)

        val close = ViewGate.check(fix(north(5.0), accuracy = 5.0), target, radius, now)
        assertFalse(close.allowed)
        assertNull(close.sector)
        assertTrue(close.message, "Mundur" in close.message)

        val closerThanAccuracy = ViewGate.check(fix(north(20.0), accuracy = 22.0), target, radius, now)
        assertFalse(closerThanAccuracy.allowed)
        assertNull(closerThanAccuracy.sector)
        assertTrue(closerThanAccuracy.message, "Mundur" in closerThanAccuracy.message)
    }

    @Test fun viewGateRefusesMissingStaleFutureInaccurateAndMockFixes() {
        val missing = ViewGate.check(null, target, radius, now)
        assertFalse(missing.allowed)
        assertNull(missing.sector)
        assertNull(missing.distanceM)

        val stale = ViewGate.check(fix(north(40.0), age = EvidenceGate.MAX_AGE_MS + 1), target, radius, now)
        assertFalse(stale.allowed)
        assertNull(stale.sector)

        val future = ViewGate.check(fix(north(40.0), age = -1), target, radius, now)
        assertFalse(future.allowed)
        assertNull(future.sector)

        val inaccurate = ViewGate.check(fix(north(40.0), accuracy = 30.0), target, radius, now)
        assertFalse(inaccurate.allowed)
        assertNull(inaccurate.sector)

        val mockBlocked = ViewGate.check(fix(north(40.0), mock = true), target, radius, now)
        assertFalse(mockBlocked.allowed)
        assertNull(mockBlocked.sector)

        val mockAllowed = ViewGate.check(fix(north(40.0), mock = true), target, radius, now, allowMock = true)
        assertTrue(mockAllowed.allowed)
        assertEquals(0, mockAllowed.sector)
    }
}
