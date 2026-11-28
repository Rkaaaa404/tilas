package id.tilas.demo

import android.content.Context
import org.json.JSONObject

data class Prompt(val id: String, val label: String, val stamp: String, val instruction: String, val observation: String, val sketch: String)
data class DemoContent(val placeId: String, val placeName: String, val accessNote: String, val chapterId: String, val title: String, val narration: String, val story: String, val prompts: List<Prompt>, val sources: List<String>) {
    fun prompt(id: String) = prompts.single { it.id == id }
    companion object {
        fun load(context: Context): DemoContent {
            val root = JSONObject(context.assets.open("fixtures/surabaya-demo.json").bufferedReader().use { it.readText() })
            require(root.getInt("schemaVersion") == 1 && root.getString("mode") == "demo")
            val p = root.getJSONObject("place")
            require(!p.getBoolean("publishedLive") && p.isNull("lat") && p.isNull("lon"))
            val c = root.getJSONObject("chapter")
            val prompts = c.getJSONArray("prompts")
            val sources = root.getJSONArray("sources")
            return DemoContent(
                placeId = p.getString("id"),
                placeName = p.getString("name"),
                accessNote = p.getString("accessNote"),
                chapterId = c.getString("id"),
                title = c.getString("title"),
                narration = c.getString("localNarration"),
                story = c.getString("story"),
                prompts = List(prompts.length()) { i ->
                    prompts.getJSONObject(i).let {
                        Prompt(it.getString("id"), it.getString("label"), it.getString("stamp"),
                            it.getString("instruction"), it.getString("observation"), it.getString("sketch"))
                    }
                },
                sources = List(sources.length()) { i ->
                    sources.getJSONObject(i).let {
                        it.getString("label") + if (it.isNull("url")) "" else "\n${it.getString("url")}"
                    }
                }
            )
        }
    }
}
