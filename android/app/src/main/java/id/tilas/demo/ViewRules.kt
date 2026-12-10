package id.tilas.demo

import kotlin.math.*

/** Great-circle bearing and circular angle arithmetic in degrees. */
object Bearing {
    fun normalize(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

    fun initial(from: GeoPoint, to: GeoPoint): Double {
        val phi1 = Math.toRadians(from.lat)
        val phi2 = Math.toRadians(to.lat)
        val dLon = Math.toRadians(to.lon - from.lon)
        val y = sin(dLon) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
        return normalize(Math.toDegrees(atan2(y, x)))
    }

    fun signedDiff(a: Double, b: Double): Double = ((a - b) % 360.0 + 540.0) % 360.0 - 180.0

    fun angularDiff(a: Double, b: Double): Double = abs(signedDiff(a, b))
}

/** Eight 45-degree compass sectors around a landmark, starting at north (0). */
object ViewSector {
    const val COUNT = 8
    val NAMES = listOf("Utara", "Timur Laut", "Timur", "Tenggara", "Selatan", "Barat Daya", "Barat", "Barat Laut")
    val SHORT = listOf("U", "TL", "T", "TG", "S", "BD", "B", "BL")

    fun of(bearingFromLandmark: Double): Int = floor((Bearing.normalize(bearingFromLandmark) + 22.5) / 45.0).toInt() % COUNT

    fun of(landmark: GeoPoint, player: GeoPoint): Int = of(Bearing.initial(landmark, player))
}

/** Compass heading tolerance and wrap-safe circular low-pass smoothing. */
object HeadingCheck {
    const val TOLERANCE_DEG = 25.0

    fun facing(deviceAzimuthDeg: Double, bearingToLandmarkDeg: Double, toleranceDeg: Double = TOLERANCE_DEG): Boolean =
        Bearing.angularDiff(deviceAzimuthDeg, bearingToLandmarkDeg) <= toleranceDeg

    fun smooth(previous: Double?, next: Double, alpha: Double = 0.2): Double =
        if (previous == null) Bearing.normalize(next)
        else Bearing.normalize(previous + alpha * Bearing.signedDiff(next, previous))
}

data class ViewStatus(
    val allowed: Boolean,
    val message: String,
    val sector: Int? = null,
    val distanceM: Double? = null,
)

/** GPS gate for viewpoint photos: fresh, accurate, inside the outer ring, and clear of the centre. */
object ViewGate {
    const val RING_FACTOR = 2.5
    const val MIN_DISTANCE_M = 10.0

    fun check(fix: PositionFix?, landmark: GeoPoint, radiusM: Double, nowMs: Long, allowMock: Boolean = false): ViewStatus {
        if (fix == null) return ViewStatus(false, "Menunggu lokasi untuk menentukan sisimu")
        val distance = landmark.distanceTo(fix.point)
        val sector = ViewSector.of(landmark, fix.point)
        if (fix.mock && !allowMock) return ViewStatus(false, "Lokasi simulasi tidak bisa dipakai untuk foto", distanceM = distance)
        if (fix.elapsedMs > nowMs || nowMs - fix.elapsedMs > EvidenceGate.MAX_AGE_MS)
            return ViewStatus(false, "Menunggu lokasi terbaru…", distanceM = distance)
        if (!fix.accuracyM.isFinite() || fix.accuracyM <= 0 || fix.accuracyM > EvidenceGate.MAX_ACCURACY_M)
            return ViewStatus(false, "Menunggu lokasi lebih akurat…", distanceM = distance)
        val maxDistance = radiusM * RING_FACTOR
        if (distance > maxDistance + fix.accuracyM)
            return ViewStatus(false, "Mendekat ke landmark · ${(distance - maxDistance).roundToInt()} m lagi", distanceM = distance)
        if (distance < max(MIN_DISTANCE_M, fix.accuracyM))
            return ViewStatus(false, "Mundur sedikit dari landmark agar sisinya terbaca", distanceM = distance)
        return ViewStatus(true, "Kamu di sisi ${ViewSector.NAMES[sector]}", sector, distance)
    }
}

/** Device orientation at shutter; [source] is "compass", "none" (GPS only), or "debug". */
data class ViewPose(
    val azimuthDeg: Double,
    val pitchDeg: Double,
    val rollDeg: Double,
    val accuracy: Int,
    val source: String,
)

data class LensInfo(
    val focalLengthMm: Double,
    val sensorWidthMm: Double,
    val sensorHeightMm: Double,
)

data class NewView(
    val sector: Int,
    val photoPath: String,
    val imageW: Int,
    val imageH: Int,
    val pose: ViewPose? = null,
    val lens: LensInfo? = null,
)

sealed interface ViewAim {
    data class Ready(val sector: Int, val source: String) : ViewAim
    data class Blocked(val message: String) : ViewAim
}

/** Combines the GPS viewpoint gate and compass heading into whether a viewpoint shot can be recorded. */
object ViewAimRules {
    const val COMPASS_GIVE_UP_MS = 10_000L

    fun aim(
        gate: ViewStatus,
        fix: PositionFix?,
        landmark: GeoPoint,
        azimuthDeg: Double?,
        compassReliable: Boolean,
        compassGaveUp: Boolean,
        debugSector: Int? = null,
    ): ViewAim {
        if (debugSector != null) return ViewAim.Ready(debugSector, "debug")
        if (!gate.allowed) return ViewAim.Blocked(gate.message)
        if (compassReliable && azimuthDeg != null && fix != null) {
            return if (HeadingCheck.facing(azimuthDeg, Bearing.initial(fix.point, landmark))) {
                ViewAim.Ready(gate.sector!!, "compass")
            } else {
                ViewAim.Blocked("Hadapkan HP ke landmark")
            }
        }
        if (compassGaveUp) return ViewAim.Ready(gate.sector!!, "none")
        return ViewAim.Blocked("Kalibrasi kompas: gerakkan HP membentuk angka 8")
    }
}
