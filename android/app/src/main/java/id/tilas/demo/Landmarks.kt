package id.tilas.demo

import org.json.JSONArray
import org.json.JSONObject

/** One kecamatan: outer rings of its (Multi)Polygon, holes ignored (OSM kecamatan have none worth keeping at this scale). */
data class Region(val id: String, val name: String, val rings: List<List<GeoPoint>>) {
    fun contains(p: GeoPoint) = rings.any { SurveyBoundary.contains(p, it) }
    val center: GeoPoint get() {
        val all = rings.maxBy { it.size }
        return GeoPoint(all.sumOf { it.lat } / all.size, all.sumOf { it.lon } / all.size)
    }
}

class Regions(val list: List<Region>, val geoJson: String) {
    private val byId = list.associateBy { it.id }
    operator fun get(id: String) = byId[id]
    fun at(p: GeoPoint) = list.firstOrNull { it.contains(p) }
    /** South-west and north-east corners around every kecamatan. */
    val bounds: Pair<GeoPoint, GeoPoint> by lazy {
        val pts = list.flatMap { it.rings.flatten() }
        GeoPoint(pts.minOf { it.lat }, pts.minOf { it.lon }) to GeoPoint(pts.maxOf { it.lat }, pts.maxOf { it.lon })
    }

    companion object {
        fun parse(json: String): Regions {
            val root = JSONObject(json)
            require(root.getString("type") == "FeatureCollection")
            require(root.getJSONObject("metadata").getString("license") == "ODbL")
            val features = root.getJSONArray("features")
            val regions = List(features.length()) { i ->
                val f = features.getJSONObject(i)
                val props = f.getJSONObject("properties")
                val geom = f.getJSONObject("geometry")
                val polys = when (geom.getString("type")) {
                    "Polygon" -> listOf(geom.getJSONArray("coordinates"))
                    "MultiPolygon" -> geom.getJSONArray("coordinates").let { a -> List(a.length()) { a.getJSONArray(it) } }
                    else -> error("Geometri kecamatan tidak didukung")
                }
                Region(props.getString("id"), props.getString("name"), polys.map { ring(it.getJSONArray(0)) })
            }
            require(regions.map { it.id }.toSet().size == regions.size) { "id kecamatan ganda" }
            return Regions(regions, json)
        }
        private fun ring(a: JSONArray) = List(a.length()) { i -> a.getJSONArray(i).let { GeoPoint(it.getDouble(1), it.getDouble(0)) } }
            .also { require(it.size >= 4 && it.first() == it.last()) { "ring tidak tertutup" } }
    }
}

enum class LandmarkCategory { monumen, museum, gedung, jembatan, taman, kapal, stasiun, stadion, pasar, air, menara }

data class Landmark(
    val id: String, val name: String, val point: GeoPoint, val radiusM: Double, val kecamatanId: String,
    val category: LandmarkCategory, val keeperId: String?, val dialogueId: String, val chapterId: String,
    val blurb: String, val accessNote: String, val sources: List<String>,
    /** Pixel sprite key; defaults to the category sprite. */
    val sprite: String = category.name
)

class LandmarkCatalog(val landmarks: List<Landmark>) {
    private val byId = landmarks.associateBy { it.id }
    operator fun get(id: String) = byId[id]
    /** Mean of all landmark points: the map's home view. */
    val center: GeoPoint get() = GeoPoint(landmarks.sumOf { it.point.lat } / landmarks.size, landmarks.sumOf { it.point.lon } / landmarks.size)

    companion object {
        /** Demo-only catalog (ADR-0003). Rejects anything that could pass as a surveyed live point. */
        fun parse(json: String, regions: Regions): LandmarkCatalog {
            val root = JSONObject(json)
            require(root.getInt("schemaVersion") == 1 && root.getString("mode") == "demo")
            val snap = root.getJSONObject("snapshot")
            require(snap.getString("license") == "ODbL")
            val arr = root.getJSONArray("landmarks")
            val list = List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                require(!o.getBoolean("surveyed")) { "${o.getString("id")}: Demo tidak boleh mengklaim sudah disurvei" }
                val p = GeoPoint(o.getDouble("lat"), o.getDouble("lon"))
                val kec = o.getString("kecamatanId")
                val region = requireNotNull(regions[kec]) { "${o.getString("id")}: kecamatan $kec tidak dikenal" }
                require(region.contains(p)) { "${o.getString("id")}: titik di luar kecamatan $kec" }
                val src = o.getJSONArray("sources")
                Landmark(
                    o.getString("id"), o.getString("name"), p, o.optDouble("radiusM", 50.0).also { require(it in 10.0..150.0) }, kec,
                    LandmarkCategory.valueOf(o.getString("category")), o.optText("keeperId"),
                    o.getString("dialogueId"), o.getString("chapterId"), o.getString("blurb"), o.getString("accessNote"),
                    List(src.length()) { src.getString(it) }.also { require(it.isNotEmpty()) },
                    o.optText("spriteId") ?: o.getString("category")
                )
            }
            require(list.map { it.id }.toSet().size == list.size) { "id landmark ganda" }
            return LandmarkCatalog(list)
        }
    }
}

data class RegionProgress(
    val region: Region,
    val landmarks: List<Landmark>,
    val captured: List<Landmark>,
    val bestStamp: String?,
    val cleared: Boolean = captured.isNotEmpty()
) {
    val got get() = captured.size
    val total get() = landmarks.size
    /** Fog lifts with the first capture in the kecamatan. */
    val fogged get() = captured.isEmpty()
    val awaitingBlow get() = captured.isNotEmpty() && !cleared
}

object Progress {
    /** [captured] maps placeId → stamp variant; [cleared] holds placeIds whose card cleared its kecamatan fog. */
    fun of(regions: Regions, catalog: LandmarkCatalog, captured: Map<String, String>, cleared: Set<String> = captured.keys): List<RegionProgress> =
        regions.list.map { r ->
            val here = catalog.landmarks.filter { it.kecamatanId == r.id }
            val got = here.filter { it.id in captured }
            RegionProgress(r, here, got, got.mapNotNull { captured[it.id] }.maxByOrNull { GameRules.VARIANTS.indexOf(it) }, got.any { it.id in cleared })
        }.sortedWith(compareByDescending<RegionProgress> { it.got }.thenByDescending { it.total }.thenBy { it.region.name })

    fun stampTier(variant: String) = GameRules.tier(variant)
}

/** Missing, blank or JSON null → null. Android's optString returns the text "null" for JSON null. */
fun JSONObject.optText(key: String): String? = if (isNull(key)) null else optString(key).ifBlank { null }
