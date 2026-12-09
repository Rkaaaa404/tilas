package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sqrt

class RegionOutlineTest {
    private fun square(id: String, x0: Double, y0: Double, size: Double = 1.0): Region =
        Region(id, id, listOf(squareRing(x0, y0, size)))

    private fun squareRing(x0: Double, y0: Double, size: Double): List<GeoPoint> {
        val p0 = GeoPoint(y0, x0)
        val p1 = GeoPoint(y0, x0 + size)
        val p2 = GeoPoint(y0 + size, x0 + size)
        val p3 = GeoPoint(y0 + size, x0)
        return listOf(p0, p1, p2, p3, p0)
    }

    private fun unorderedEdge(a: GeoPoint, b: GeoPoint): Pair<GeoPoint, GeoPoint> =
        if (a.lat < b.lat || (a.lat == b.lat && a.lon <= b.lon)) a to b else b to a

    private fun segmentsOf(lines: List<List<GeoPoint>>): List<Pair<GeoPoint, GeoPoint>> =
        lines.flatMap { line -> (0 until line.lastIndex).map { i -> unorderedEdge(line[i], line[i + 1]) } }

    private fun distanceToRingM(m: GeoPoint, ring: List<GeoPoint>): Double {
        val kx = 111_320.0 * cos(Math.toRadians(m.lat))
        val ky = 110_540.0
        var best = Double.POSITIVE_INFINITY
        for (i in 0 until ring.lastIndex) {
            val ax = (ring[i].lon - m.lon) * kx
            val ay = (ring[i].lat - m.lat) * ky
            val bx = (ring[i + 1].lon - m.lon) * kx
            val by = (ring[i + 1].lat - m.lat) * ky
            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val d = if (lenSq == 0.0) {
                sqrt(ax * ax + ay * ay)
            } else {
                val t = (-(ax * dx + ay * dy) / lenSq).coerceIn(0.0, 1.0)
                val px = ax + t * dx
                val py = ay + t * dy
                sqrt(px * px + py * py)
            }
            if (d < best) best = d
        }
        return best
    }

    @Test fun emptyListGivesEmptyResult() {
        assertEquals(emptyList<List<GeoPoint>>(), RegionOutline.of(emptyList()))
    }

    @Test fun singleSquareGivesFourEdges() {
        val lines = RegionOutline.of(listOf(square("a", 0.0, 0.0)))
        assertEquals(4, segmentsOf(lines).size)
    }

    @Test fun twoAdjacentSquaresDropSharedEdge() {
        val lines = RegionOutline.of(listOf(square("a", 0.0, 0.0), square("b", 1.0, 0.0)))
        val segments = segmentsOf(lines)
        assertEquals(6, segments.size)
        val shared = unorderedEdge(GeoPoint(0.0, 1.0), GeoPoint(1.0, 1.0))
        assertFalse(shared in segments)
    }

    @Test fun twoDisjointSquaresGiveEightSegments() {
        val lines = RegionOutline.of(listOf(square("a", 0.0, 0.0), square("b", 3.0, 0.0)))
        assertEquals(8, segmentsOf(lines).size)
    }

    @Test fun fourRealKecamatanOutlineHasNoInternalFragments() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "content/places").isDirectory }
        val all = Regions.parse(File(root, "content/maps/surabaya-kecamatan.geojson").readText()).list
        val wanted = setOf("gubeng", "sukolilo", "mulyorejo", "tegalsari")
        val selected = all.filter { it.id in wanted }
        assertEquals(4, selected.size)

        val lines = RegionOutline.of(selected)
        val directedSegments = lines.flatMap { line -> (0 until line.lastIndex).map { line[it] to line[it + 1] } }
        assertEquals(131, directedSegments.size)

        for ((a, b) in directedSegments) {
            val owner = selected.first { r ->
                r.rings.any { ring -> (0 until ring.lastIndex).any { ring[it] == a && ring[it + 1] == b } }
            }
            val mid = GeoPoint((a.lat + b.lat) * 0.5, (a.lon + b.lon) * 0.5)
            for (other in selected) {
                if (other.id == owner.id) continue
                for (ring in other.rings) {
                    val dist = distanceToRingM(mid, ring)
                    assertTrue(
                        "Midpoint of $a-$b (${owner.id}) is only $dist m from ${other.id}",
                        dist >= RegionOutline.TOLERANCE_M
                    )
                }
            }
        }
    }

    @Test fun nearlySharedEdgeWithDifferentVerticesIsDropped() {
        val lat0 = -7.26
        val lat1 = -7.25
        val latMid = -7.255
        val lon0 = 112.74
        val lon1 = 112.75
        val lon2 = 112.76
        val shift5m = 0.000045 // ~5 m at lat -7.255

        val a = square("a", lon0, lat0, size = 0.01)
        val bRing = listOf(
            GeoPoint(lat0, lon1),
            GeoPoint(lat0, lon2),
            GeoPoint(lat1, lon2),
            GeoPoint(lat1, lon1),
            GeoPoint(latMid, lon1 + shift5m),
            GeoPoint(lat0, lon1)
        )
        val b = Region("b", "b", listOf(bRing))

        val lines = RegionOutline.of(listOf(a, b))
        val directedSegments = lines.flatMap { line -> (0 until line.lastIndex).map { line[it] to line[it + 1] } }
        assertEquals(6, directedSegments.size)
        for ((p, q) in directedSegments) {
            val midLon = (p.lon + q.lon) * 0.5
            assertTrue("Returned segment $p-$q lies on the shared border", abs(midLon - lon1) > 0.001)
        }
    }

    @Test fun enclaveInsideAnotherRegionIsDropped() {
        val aOuter = squareRing(112.74, -7.26, size = 0.01)
        val enclave = squareRing(112.763, -7.257, size = 0.004)
        val a = Region("a", "a", listOf(aOuter, enclave))
        val b = square("b", 112.76, -7.26, size = 0.01)

        val enclaveEdges = (0 until enclave.lastIndex).map { unorderedEdge(enclave[it], enclave[it + 1]) }.toSet()
        val segments = segmentsOf(RegionOutline.of(listOf(a, b)))
        assertEquals(8, segments.size)
        assertTrue(segments.none { it in enclaveEdges })
    }
}
