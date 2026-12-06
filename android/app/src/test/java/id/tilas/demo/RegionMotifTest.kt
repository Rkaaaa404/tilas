package id.tilas.demo

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RegionMotifTest {
    private val kecamatan: Set<String> by lazy {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "content/places").isDirectory }
        val features = JSONObject(File(root, "content/maps/surabaya-kecamatan.geojson").readText()).getJSONArray("features")
        (0 until features.length()).map { features.getJSONObject(it).getJSONObject("properties").getString("id") }.toSet()
    }

    @Test fun everyKecamatanHasExactlyOneMotif() {
        assertEquals(31, kecamatan.size)
        assertEquals(kecamatan, RegionMotif.entries.flatMap { it.kecamatan }.toSet())
        assertEquals("a kecamatan is listed twice", RegionMotif.entries.sumOf { it.kecamatan.size }, kecamatan.size)
        kecamatan.forEach { RegionMotif.of(it) }
    }

    @Test fun tilesAreRectangularPixelGrids() {
        for (m in RegionMotif.entries) {
            assertTrue(m.name, m.tile.isNotEmpty() && m.tile.all { it.length == m.tile[0].length })
            assertTrue(m.name, m.tile.joinToString("").all { it in ".#o" } && '#' in m.tile.joinToString(""))
        }
    }

    @Test fun unknownKecamatanFallsBackInsteadOfCrashing() {
        assertEquals(RegionMotif.KOTA_LAMA, RegionMotif.of("bukan-kecamatan"))
    }
}
