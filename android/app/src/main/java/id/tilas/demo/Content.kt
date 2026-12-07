package id.tilas.demo

import android.content.Context
import org.json.JSONObject

data class Prompt(val id: String, val label: String, val stamp: String, val instruction: String, val observation: String, val sketch: String)

/** A chapter template (history: Aksara/Pilar, legend: Arus/Sosok (path id "tepian")). Several landmarks share one template. */
data class Chapter(val id: String, val kind: String, val title: String, val narration: String, val story: String,
                   val prompts: List<Prompt>, val sources: List<String>) {
    fun prompt(id: String) = prompts.single { it.id == id }
}

/** Everything the Demo reads from content/: chapters, kecamatan, landmarks and VN dialogues. */
class DemoContent(val chapters: Map<String, Chapter>, val regions: Regions, val catalog: LandmarkCatalog, private val dialogueJson: Map<String, String>) {
    fun chapter(id: String) = requireNotNull(chapters[id]) { "Bab $id tidak ada" }
    fun landmark(placeId: String) = requireNotNull(catalog[placeId]) { "Landmark $placeId tidak ada" }
    fun dialogue(placeId: String): DialogueGraph {
        val l = landmark(placeId)
        return DialogueGraph.parse(requireNotNull(dialogueJson[l.dialogueId]) { "Dialog ${l.dialogueId} tidak ada" }, mapOf("place" to l.name))
    }

    /** Every cross-reference must resolve; a broken content file fails here, not mid-play. */
    fun validate(): List<String> = catalog.landmarks.flatMap { l ->
        val ch = chapters[l.chapterId] ?: return@flatMap listOf("${l.id}: bab ${l.chapterId} tidak ada")
        val raw = dialogueJson[l.dialogueId] ?: return@flatMap listOf("${l.id}: dialog ${l.dialogueId} tidak ada")
        DialogueGraph.parse(raw, mapOf("place" to l.name)).validate(ch.prompts.map { it.id }.toSet()).map { "${l.id}/${l.dialogueId}: $it" }
    }

    companion object {
        fun load(context: Context): DemoContent {
            fun read(path: String) = context.assets.open(path).bufferedReader().use { it.readText() }
            val landmarks = read("places/surabaya-landmarks.json")
            return parse(read("fixtures/surabaya-demo-v2.json"), read("maps/surabaya-kecamatan.geojson"), landmarks,
                dialogueIds(landmarks).associateWith { read("dialogue/$it.json") })
        }

        /** Dialogue files are whatever the catalog names; no hand-kept list to drift. */
        fun dialogueIds(landmarksJson: String): Set<String> {
            val arr = JSONObject(landmarksJson).getJSONArray("landmarks")
            return List(arr.length()) { arr.getJSONObject(it).getString("dialogueId") }.toSet()
        }

        fun parse(chaptersJson: String, regionsJson: String, landmarksJson: String, dialogues: Map<String, String>): DemoContent {
            val root = JSONObject(chaptersJson)
            require(root.getInt("schemaVersion") == 2 && root.getString("mode") == "demo")
            val srcArr = root.getJSONArray("sources")
            val sources = List(srcArr.length()) { srcArr.getJSONObject(it) }.associate {
                it.getString("id") to it.getString("label") + if (it.isNull("url")) "" else "\n${it.getString("url")}"
            }
            val chArr = root.getJSONArray("chapters")
            val chapters = List(chArr.length()) { i ->
                val c = chArr.getJSONObject(i)
                val prompts = c.getJSONArray("prompts")
                val ids = c.getJSONArray("sourceIds")
                Chapter(c.getString("id"), c.getString("kind"), c.getString("title"), c.getString("localNarration"), c.getString("story"),
                    List(prompts.length()) { j -> prompts.getJSONObject(j).let {
                        Prompt(it.getString("id"), it.getString("label"), it.getString("stamp"), it.getString("instruction"), it.getString("observation"), it.getString("sketch"))
                    } },
                    List(ids.length()) { j -> requireNotNull(sources[ids.getString(j)]) { "sumber ${ids.getString(j)} tidak ada" } })
            }.associateBy { it.id }
            val regions = Regions.parse(regionsJson)
            return DemoContent(chapters, regions, LandmarkCatalog.parse(landmarksJson, regions), dialogues)
                .also { c -> c.validate().let { require(it.isEmpty()) { it.joinToString("\n") } } }
        }
    }
}
