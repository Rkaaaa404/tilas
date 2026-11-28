package id.tilas.demo

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

data class SurveyPlace(val id: String, val name: String, val center: GeoPoint, val radiusM: Double, val aliases: List<String>, val chapterId: String, val accessNote: String)
data class SurveyCatalog(val places: List<SurveyPlace>, val review: List<String>) {
    companion object {
        fun load(context: Context): SurveyCatalog = parse(context.assets.open("places/surabaya-live.json").bufferedReader().use { it.readText() })
        fun parse(json: String): SurveyCatalog {
            val root = JSONObject(json)
            require(root.getInt("schemaVersion") == 1 && root.getString("mode") == "live" && root.getString("city") == "Surabaya")
            val entries = root.getJSONArray("places")
            if (root.isNull("boundary")) return SurveyCatalog(emptyList(), listOf("Batas administratif terverifikasi belum tersedia; semua titik live dikunci."))
            val boundary = root.getJSONObject("boundary")
            require(boundary.getString("sourceUrl").startsWith("https://"))
            require(boundary.getString("reviewedBy").isNotBlank())
            require(!LocalDate.parse(boundary.getString("verifiedAt")).isAfter(LocalDate.now()))
            require(boundary.getString("type") == "Polygon") // Explicitly reject unsupported geometry instead of guessing.
            val coordinates = boundary.getJSONArray("coordinates")
            require(coordinates.length() == 1) { "Polygon dengan lubang memerlukan tinjauan tambahan" }
            val ringJson = coordinates.getJSONArray(0)
            val ring = List(ringJson.length()) { i -> ringJson.getJSONArray(i).let { GeoPoint(it.getDouble(1), it.getDouble(0)) } }
            require(ring.size >= 4 && ring.first() == ring.last())
            val review = mutableListOf<String>()
            val candidates = mutableListOf<SurveyPlace>()
            for (i in 0 until entries.length()) {
                val p = entries.getJSONObject(i)
                try {
                    require(p.getBoolean("publishedLive") && p.getString("mode") == "live")
                    require(!LocalDate.parse(p.getString("surveyedAt")).isAfter(LocalDate.now()))
                    require(p.getString("surveyedBy").isNotBlank())
                    require(p.getString("sourceUrl").startsWith("https://"))
                    require(p.getString("relation").isNotBlank() && p.getString("accessNote").isNotBlank())
                    require(p.getString("chapterId").isNotBlank())
                    val center = GeoPoint(p.getDouble("lat"), p.getDouble("lon"))
                    val radius = p.getDouble("radiusM")
                    require(radius in 1.0..150.0 && SurveyBoundary.coversRadius(center, radius, ring))
                    val aliases = p.getJSONArray("aliases")
                    candidates += SurveyPlace(p.getString("id"), p.getString("name"), center, radius,
                        listOf(p.getString("name")) + List(aliases.length()) { aliases.getString(it) }, p.getString("chapterId"), p.getString("accessNote"))
                } catch (_: Exception) { review += "${p.optString("id", "baris-$i")}: data survei/batas tidak lolos validasi" }
            }
            val duplicateIds = candidates.groupBy { it.id }.filterValues { it.size > 1 }.keys
            val ambiguous = candidates.flatMap { p -> p.aliases.map { AliasMatcher.normalize(it) to p.id } }
                .groupBy({ it.first }, { it.second }).filterValues { it.distinct().size > 1 }.values.flatten().toSet()
            val rejected = duplicateIds + ambiguous
            rejected.forEach { review += "$it: ID atau alias ambigu; perlu tinjauan" }
            return SurveyCatalog(candidates.filterNot { it.id in rejected }, review)
        }
    }
}
