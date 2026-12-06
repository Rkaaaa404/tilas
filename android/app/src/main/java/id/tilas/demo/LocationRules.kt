package id.tilas.demo

import java.text.Normalizer
import java.util.Locale
import kotlin.math.*

data class GeoPoint(val lat: Double, val lon: Double) {
    init { require(lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0) }
    fun distanceTo(other: GeoPoint): Double {
        val dLat = Math.toRadians(other.lat - lat)
        val dLon = Math.toRadians(other.lon - lon)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat)) * cos(Math.toRadians(other.lat)) * sin(dLon / 2).pow(2)
        return 6371000.0 * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    /** "7.24580° LS · 112.73780° BT": five decimals is about a metre; Locale.ROOT keeps the dot in Indonesian locales. */
    fun latLonText(): String =
        String.format(Locale.ROOT, "%.5f° %s · %.5f° %s", abs(lat), if (lat < 0) "LS" else "LU", abs(lon), if (lon < 0) "BB" else "BT")
}

data class PositionFix(val point: GeoPoint, val accuracyM: Double, val elapsedMs: Long, val mock: Boolean = false)
data class ArrivalStatus(val message: String = "Menunggu posisi", val distanceM: Double? = null, val accuracyM: Double? = null, val count: Int = 0, val unlocked: Boolean = false)

/** Foreground gate: distinct, recent, accurate fixes. Unlock is latched until this encounter ends. */
class ArrivalGate(private val target: GeoPoint, private val radiusM: Double = 50.0, private val allowMock: Boolean = false) {
    init { require(radiusM.isFinite() && radiusM in 1.0..150.0) }
    private var lastMs = Long.MIN_VALUE
    private var count = 0
    private var unlocked = false
    fun update(fix: PositionFix, nowMs: Long): ArrivalStatus {
        val distance = target.distanceTo(fix.point)
        fun status(message: String) = ArrivalStatus(message, distance, fix.accuracyM, count, unlocked)
        if (unlocked) return status("Kedatangan sudah tersimpan")
        if (fix.elapsedMs > nowMs || nowMs - fix.elapsedMs > 10_000 || fix.elapsedMs <= lastMs) {
            count = 0
            return status("Posisi kedaluwarsa atau berulang")
        }
        val gap = if (lastMs == Long.MIN_VALUE) 0 else fix.elapsedMs - lastMs
        lastMs = fix.elapsedMs
        if (fix.mock && !allowMock) { count = 0; return status("Lokasi simulasi ditolak untuk live") }
        if (!fix.accuracyM.isFinite() || fix.accuracyM <= 0 || fix.accuracyM > minOf(25.0, radiusM)) {
            count = 0; return status("Menunggu posisi lebih akurat")
        }
        if (distance > radiusM) { count = 0; return status("Di luar radius") }
        if (gap > 5000 || (count > 0 && gap < 500)) count = 0
        count++
        unlocked = count >= 2
        return status(if (unlocked) "Kedatangan tervalidasi" else "Di dalam radius • perlu satu bacaan lagi")
    }
}

data class EvidenceStatus(val allowed: Boolean, val message: String, val distanceM: Double? = null)

/**
 * The photo or sketch is taken at the place (ADR-0006): arrival stays latched, but evidence needs a fresh, accurate fix
 * within the radius plus the fix's own accuracy as drift allowance.
 */
object EvidenceGate {
    const val MAX_AGE_MS = 30_000L
    const val MAX_ACCURACY_M = 25.0
    fun check(fix: PositionFix?, target: GeoPoint, radiusM: Double, nowMs: Long, allowMock: Boolean = false): EvidenceStatus {
        if (fix == null) return EvidenceStatus(false, "Menunggu lokasi untuk memastikan kamu di sini")
        val distance = target.distanceTo(fix.point)
        if (fix.mock && !allowMock) return EvidenceStatus(false, "Lokasi simulasi tidak bisa dipakai untuk foto", distance)
        if (fix.elapsedMs > nowMs || nowMs - fix.elapsedMs > MAX_AGE_MS) return EvidenceStatus(false, "Menunggu lokasi terbaru…", distance)
        if (!fix.accuracyM.isFinite() || fix.accuracyM <= 0 || fix.accuracyM > MAX_ACCURACY_M)
            return EvidenceStatus(false, "Menunggu lokasi lebih akurat…", distance)
        if (distance > radiusM + fix.accuracyM)
            return EvidenceStatus(false, "Kembali ke dekat lokasi untuk memotret · ${(distance - radiusM).roundToInt()} m lagi", distance)
        return EvidenceStatus(true, "Kamu di lokasi", distance)
    }
}

object AliasMatcher {
    fun normalize(name: String): String = Normalizer.normalize(name, Normalizer.Form.NFKD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()
        .replace(Regex("^(jalan|jl|monumen)\\s+"), "")
    fun match(name: String, aliases: Map<String, List<String>>): List<String> =
        aliases.filterValues { values -> values.any { normalize(it) == normalize(name) } }.keys.sorted()
    // Zero = unmatched; >1 = ambiguous and must never be auto-published.
}

object SurveyBoundary {
    fun contains(point: GeoPoint, ring: List<GeoPoint>): Boolean {
        if (ring.size < 4 || ring.first() != ring.last()) return false
        var inside = false
        for (i in 0 until ring.lastIndex) {
            val a = ring[i]; val b = ring[i + 1]
            if ((a.lat > point.lat) != (b.lat > point.lat) &&
                point.lon < (b.lon - a.lon) * (point.lat - a.lat) / (b.lat - a.lat) + a.lon) inside = !inside
        }
        return inside
    }
    fun coversRadius(center: GeoPoint, radiusM: Double, ring: List<GeoPoint>): Boolean {
        if (!contains(center, ring)) return false
        // Conservative local tangent distance to EVERY edge; catches narrow boundary intrusions.
        val scaleX = 6371000.0 * cos(Math.toRadians(center.lat)) * Math.PI / 180
        val scaleY = 6371000.0 * Math.PI / 180
        return (0 until ring.lastIndex).all { i ->
            val ax = (ring[i].lon - center.lon) * scaleX; val ay = (ring[i].lat - center.lat) * scaleY
            val bx = (ring[i + 1].lon - center.lon) * scaleX; val by = (ring[i + 1].lat - center.lat) * scaleY
            val dx = bx - ax; val dy = by - ay
            val length = dx * dx + dy * dy
            val t = if (length == 0.0) 0.0 else (-(ax * dx + ay * dy) / length).coerceIn(0.0, 1.0)
            hypot(ax + t * dx, ay + t * dy) > radiusM + 2.0
        }
    }
}
