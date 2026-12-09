package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class LandmarksTest {
    private val square = """{"type":"FeatureCollection","metadata":{"license":"ODbL"},"features":[
        {"type":"Feature","properties":{"id":"a","name":"A"},"geometry":{"type":"Polygon","coordinates":[[[0,0],[1,0],[1,1],[0,1],[0,0]]]}},
        {"type":"Feature","properties":{"id":"b","name":"B"},"geometry":{"type":"MultiPolygon","coordinates":[[[[2,0],[3,0],[3,1],[2,1],[2,0]]],[[[4,0],[5,0],[5,1],[4,1],[4,0]]]]}}]}"""
    private val regions = Regions.parse(square)

    private fun landmark(id: String, kec: String, lat: Double, lon: Double, surveyed: Boolean = false) =
        """{"id":"$id","name":"$id","lat":$lat,"lon":$lon,"kecamatanId":"$kec","category":"gedung","dialogueId":"d","chapterId":"c",
           "blurb":"x","accessNote":"x","surveyed":$surveyed,"sources":["https://www.openstreetmap.org/node/1"]}"""
    private fun catalog(vararg l: String) =
        """{"schemaVersion":1,"mode":"demo","snapshot":{"source":"osm","fetchedAt":"2026-12-01","license":"ODbL"},"landmarks":[${l.joinToString(",")}]}"""

    @Test fun regionsFindPointsInPolygonAndMultiPolygon() {
        assertEquals("a", regions.at(GeoPoint(0.5, 0.5))?.id)
        assertEquals("b", regions.at(GeoPoint(0.5, 4.5))?.id)
        assertNull(regions.at(GeoPoint(0.5, 1.5)))
    }

    @Test fun catalogAcceptsPointInsideItsKecamatan() {
        val c = LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5)), regions)
        assertEquals(50.0, c["x"]!!.radiusM, 0.0)
        assertNull(c["x"]!!.keeperId)
    }

    @Test(expected = IllegalArgumentException::class) fun catalogRejectsPointOutsideNamedKecamatan() {
        LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 2.5)), regions)
    }

    @Test(expected = IllegalArgumentException::class) fun catalogRejectsDuplicateIds() {
        LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5), landmark("x", "b", 0.5, 2.5)), regions)
    }

    @Test(expected = IllegalArgumentException::class) fun demoCatalogCannotClaimSurvey() {
        LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5, surveyed = true)), regions)
    }

    @Test fun firstCaptureLiftsFogAndBestStampWins() {
        val c = LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5), landmark("y", "a", 0.2, 0.2), landmark("z", "b", 0.5, 2.5)), regions)
        val p = Progress.of(regions, c, mapOf("x" to "Rapi", "y" to "Sayap")).associateBy { it.region.id }
        assertFalse(p["a"]!!.fogged); assertEquals(2, p["a"]!!.got); assertEquals("Sayap", p["a"]!!.bestStamp)
        assertTrue(p["b"]!!.fogged); assertEquals(0, p["b"]!!.got); assertEquals(1, p["b"]!!.total)
        assertEquals("Emas", Progress.stampTier("Sayap"))
    }

    @Test fun capturedRegionWithoutClearedCardAwaitsBlow() {
        val c = LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5), landmark("z", "b", 0.5, 2.5)), regions)
        val p = Progress.of(regions, c, mapOf("x" to "Rapi"), cleared = emptySet()).associateBy { it.region.id }
        assertFalse(p["a"]!!.fogged)
        assertFalse(p["a"]!!.cleared)
        assertTrue(p["a"]!!.awaitingBlow)
        assertTrue(p["b"]!!.fogged)
        assertFalse(p["b"]!!.awaitingBlow)
    }

    @Test fun regionWithAnyClearedCardIsNotAwaitingBlow() {
        val c = LandmarkCatalog.parse(catalog(landmark("x", "a", 0.5, 0.5), landmark("y", "a", 0.2, 0.2)), regions)
        val p = Progress.of(regions, c, mapOf("x" to "Rapi", "y" to "Sayap"), cleared = setOf("x")).associateBy { it.region.id }
        assertTrue(p["a"]!!.cleared)
        assertFalse(p["a"]!!.awaitingBlow)
    }

    @Test fun realContentLoadsAndCrossReferencesResolve() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "content/places").isDirectory }
        fun read(p: String) = File(root, "content/$p").readText()
        val c = DemoContent.parse(read("fixtures/surabaya-demo-v2.json"), read("maps/surabaya-kecamatan.geojson"),
            read("places/surabaya-landmarks.json"), DemoContent.dialogueIds(read("places/surabaya-landmarks.json")).associateWith { read("dialogue/$it.json") })
        assertEquals(31, c.regions.list.size)
        assertTrue(c.catalog.landmarks.size >= 40)
        assertTrue(c.catalog.landmarks.count { it.keeperId != null } in 2..3)
        // Every kecamatan has at least one landmark, so no Wilayah card is empty.
        val progress = Progress.of(c.regions, c.catalog, emptyMap())
        assertEquals(emptyList<String>(), progress.filter { it.total == 0 }.map { it.region.id })
        // The neutral everyday-landmark chapter is in use and resolves its own dialogue paths (validate() ran in parse).
        assertEquals("sudut-kota", c.landmark("infinits-park").chapterId)
        assertEquals("garuda", c.landmark("garuda-mukti").sprite)
        assertEquals(setOf("aksara", "tepian"), c.chapter("sudut-kota").prompts.map { it.id }.toSet())
        assertTrue(c.dialogue("kebun-binatang")["a"].text.startsWith("Kebun Binatang Surabaya"))
        assertTrue(c.dialogue("tugu-pahlawan").nodes.values.any { it.speaker == "penjaga" })
    }
}
