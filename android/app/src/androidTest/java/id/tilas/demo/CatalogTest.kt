package id.tilas.demo

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    // Synthetic boundary for parser tests; never bundled as a Surabaya boundary.
    private val valid = """{
      "schemaVersion":1,"mode":"live","city":"Surabaya",
      "boundary":{"type":"Polygon","sourceUrl":"https://example.org/test-boundary","reviewedBy":"test","verifiedAt":"2026-01-01","coordinates":[[[112.74,-7.26],[112.76,-7.26],[112.76,-7.24],[112.74,-7.24],[112.74,-7.26]]]},
      "places":[{"id":"test","name":"Tugu Test","mode":"live","publishedLive":true,"surveyedAt":"2026-01-01","surveyedBy":"test","sourceUrl":"https://example.org/test","relation":"test theme","accessNote":"test only","chapterId":"test-chapter","lat":-7.25,"lon":112.75,"radiusM":50,"aliases":["Monumen Tugu Test"]}]
    }"""
    /** Android's org.json turns JSON null into "null" for optString (the JVM test library does not), so this runs on device. */
    @Test fun landmarkWithoutKeeperHasNoPenjaga() {
        val c = DemoContent.load(ApplicationProvider.getApplicationContext<Context>())
        assertNull(c.landmark("kantor-gubernur").keeperId)
        assertEquals(setOf("tugu-pahlawan", "jembatan-merah", "balai-pemuda"), c.catalog.landmarks.filter { it.keeperId != null }.map { it.id }.toSet())
    }

    @Test fun bundledCatalogPublishesNothingWithoutSurvey() {
        val catalog = SurveyCatalog.load(ApplicationProvider.getApplicationContext<Context>())
        assertTrue(catalog.places.isEmpty())
        assertTrue(catalog.review.isNotEmpty())
    }
    @Test fun surveyedPointInsideBoundaryIsAccepted() {
        assertEquals("test", SurveyCatalog.parse(valid).places.single().id)
    }
    @Test fun unsurveyedOrOutsidePointIsQuarantined() {
        for (change in listOf("surveyedAt", "outside")) {
            val json = JSONObject(valid)
            val place = json.getJSONArray("places").getJSONObject(0)
            if (change == "outside") place.put("lat", -7.20) else place.put("surveyedAt", JSONObject.NULL)
            val result = SurveyCatalog.parse(json.toString())
            assertTrue(result.places.isEmpty()); assertEquals(1, result.review.size)
        }
    }
    @Test fun ambiguousAliasQuarantinesBothCandidates() {
        val json = JSONObject(valid)
        val places = json.getJSONArray("places")
        places.put(JSONObject(places.getJSONObject(0).toString()).put("id", "second"))
        val result = SurveyCatalog.parse(json.toString())
        assertTrue(result.places.isEmpty()); assertEquals(2, result.review.size)
    }
}
