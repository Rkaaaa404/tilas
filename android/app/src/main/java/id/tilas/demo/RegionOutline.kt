package id.tilas.demo

import kotlin.math.cos

/**
 * Outer border polylines of a set of [Region]s: drops every ring segment whose midpoint lies inside
 * another region in the set or within [TOLERANCE_M] metres of another region's border, so neighboring
 * cleared kecamatan merge cleanly even when OSM vertices do not match exactly.
 */
object RegionOutline {
    const val TOLERANCE_M = 20.0
    private const val BBOX_PAD_DEG = 0.0003
    private const val KX_EQUATOR_M = 111_320.0
    private const val KY_M = 110_540.0

    private class Box(val minLat: Double, val maxLat: Double, val minLon: Double, val maxLon: Double) {
        fun contains(lat: Double, lon: Double) = lat in minLat..maxLat && lon in minLon..maxLon
    }

    private fun boxOf(region: Region): Box {
        var minLat = Double.POSITIVE_INFINITY
        var maxLat = Double.NEGATIVE_INFINITY
        var minLon = Double.POSITIVE_INFINITY
        var maxLon = Double.NEGATIVE_INFINITY
        for (ring in region.rings) {
            for (p in ring) {
                if (p.lat < minLat) minLat = p.lat
                if (p.lat > maxLat) maxLat = p.lat
                if (p.lon < minLon) minLon = p.lon
                if (p.lon > maxLon) maxLon = p.lon
            }
        }
        return Box(minLat - BBOX_PAD_DEG, maxLat + BBOX_PAD_DEG, minLon - BBOX_PAD_DEG, maxLon + BBOX_PAD_DEG)
    }

    private fun pointInRing(lat: Double, lon: Double, ring: List<GeoPoint>): Boolean {
        var inside = false
        for (i in 0 until ring.lastIndex) {
            val x1 = ring[i].lon
            val y1 = ring[i].lat
            val x2 = ring[i + 1].lon
            val y2 = ring[i + 1].lat
            if ((y1 > lat) != (y2 > lat) && lon < (x2 - x1) * (lat - y1) / (y2 - y1) + x1) {
                inside = !inside
            }
        }
        return inside
    }

    private fun nearRing(lat: Double, lon: Double, kx: Double, ring: List<GeoPoint>): Boolean {
        val tolSq = TOLERANCE_M * TOLERANCE_M
        for (i in 0 until ring.lastIndex) {
            val ax = (ring[i].lon - lon) * kx
            val ay = (ring[i].lat - lat) * KY_M
            val bx = (ring[i + 1].lon - lon) * kx
            val by = (ring[i + 1].lat - lat) * KY_M
            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val distSq = if (lenSq == 0.0) {
                ax * ax + ay * ay
            } else {
                val t = (-(ax * dx + ay * dy) / lenSq).coerceIn(0.0, 1.0)
                val px = ax + t * dx
                val py = ay + t * dy
                px * px + py * py
            }
            if (distSq <= tolSq) return true
        }
        return false
    }

    fun of(regions: List<Region>): List<List<GeoPoint>> {
        if (regions.isEmpty()) return emptyList()
        val boxes = regions.map(::boxOf)
        val lines = mutableListOf<List<GeoPoint>>()
        for (rIdx in regions.indices) {
            for (ring in regions[rIdx].rings) {
                var current: MutableList<GeoPoint>? = null
                for (i in 0 until ring.lastIndex) {
                    val a = ring[i]
                    val b = ring[i + 1]
                    val mLat = (a.lat + b.lat) * 0.5
                    val mLon = (a.lon + b.lon) * 0.5
                    val kx = KX_EQUATOR_M * cos(Math.toRadians(mLat))
                    var dropped = false
                    for (otherIdx in regions.indices) {
                        if (otherIdx == rIdx || !boxes[otherIdx].contains(mLat, mLon)) continue
                        val otherRings = regions[otherIdx].rings
                        for (otherRing in otherRings) {
                            if (pointInRing(mLat, mLon, otherRing) || nearRing(mLat, mLon, kx, otherRing)) {
                                dropped = true
                                break
                            }
                        }
                        if (dropped) break
                    }
                    if (!dropped) {
                        if (current == null) {
                            current = mutableListOf(a, b)
                            lines.add(current)
                        } else {
                            current.add(b)
                        }
                    } else {
                        current = null
                    }
                }
            }
        }
        return lines
    }
}
