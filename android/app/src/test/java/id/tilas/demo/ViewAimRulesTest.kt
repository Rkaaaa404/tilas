package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewAimRulesTest {
    private val landmark = GeoPoint(-7.2458, 112.7378)
    private val radiusM = 50.0
    private val nowMs = 100_000L

    private fun south(m: Double) = GeoPoint(landmark.lat - m / 111_195.0, landmark.lon)

    private fun freshFix(point: GeoPoint, accuracyM: Double = 8.0) =
        PositionFix(point, accuracyM, nowMs - 1_000L, mock = false)

    @Test fun facingLandmarkFromSouthIsReadyWithCompass() {
        val fix = freshFix(south(40.0))
        val gate = ViewGate.check(fix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = fix,
            landmark = landmark,
            azimuthDeg = 350.0,
            compassReliable = true,
            compassGaveUp = false,
        )
        assertEquals(ViewAim.Ready(4, "compass"), aim)
    }

    @Test fun facingAwayFromLandmarkIsBlocked() {
        val fix = freshFix(south(40.0))
        val gate = ViewGate.check(fix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = fix,
            landmark = landmark,
            azimuthDeg = 180.0,
            compassReliable = true,
            compassGaveUp = false,
        )
        assertTrue("Expected Blocked, got $aim", aim is ViewAim.Blocked)
        assertTrue((aim as ViewAim.Blocked).message, "Hadapkan" in aim.message)
    }

    @Test fun unreliableCompassBeforeGiveUpPromptsCalibration() {
        val fix = freshFix(south(40.0))
        val gate = ViewGate.check(fix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = fix,
            landmark = landmark,
            azimuthDeg = 0.0,
            compassReliable = false,
            compassGaveUp = false,
        )
        assertTrue("Expected Blocked, got $aim", aim is ViewAim.Blocked)
        assertTrue((aim as ViewAim.Blocked).message, "Kalibrasi" in aim.message)
    }

    @Test fun compassGiveUpAllowsGpsOnlyShot() {
        val fix = freshFix(south(40.0))
        val gate = ViewGate.check(fix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = fix,
            landmark = landmark,
            azimuthDeg = null,
            compassReliable = false,
            compassGaveUp = true,
        )
        assertEquals(ViewAim.Ready(4, "none"), aim)
    }

    @Test fun missingAzimuthBeforeGiveUpPromptsCalibration() {
        val fix = freshFix(south(40.0))
        val gate = ViewGate.check(fix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = fix,
            landmark = landmark,
            azimuthDeg = null,
            compassReliable = true,
            compassGaveUp = false,
        )
        assertTrue("Expected Blocked, got $aim", aim is ViewAim.Blocked)
        assertTrue((aim as ViewAim.Blocked).message, "Kalibrasi" in aim.message)
    }

    @Test fun blockedGateWinsOverGoodCompass() {
        val tooFarFix = freshFix(south(200.0))
        val gate = ViewGate.check(tooFarFix, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = tooFarFix,
            landmark = landmark,
            azimuthDeg = 0.0,
            compassReliable = true,
            compassGaveUp = false,
        )
        assertEquals(ViewAim.Blocked(gate.message), aim)
    }

    @Test fun debugSectorWinsOverBlockedGate() {
        val gate = ViewGate.check(null, landmark, radiusM, nowMs)
        val aim = ViewAimRules.aim(
            gate = gate,
            fix = null,
            landmark = landmark,
            azimuthDeg = null,
            compassReliable = false,
            compassGaveUp = false,
            debugSector = 3,
        )
        assertEquals(ViewAim.Ready(3, "debug"), aim)
    }
}
