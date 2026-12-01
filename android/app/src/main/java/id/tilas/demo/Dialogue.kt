package id.tilas.demo

import org.json.JSONObject

data class DialogueChoice(val label: String, val next: String)
data class DialogueNode(val id: String, val speaker: String, val portrait: String, val text: String,
                        val next: String?, val choices: List<DialogueChoice>, val path: String?)

/** A small VN graph: every node ends in exactly one of next / choices / path; a path ends the dialogue. */
class DialogueGraph(val id: String, val start: String, val nodes: Map<String, DialogueNode>) {
    operator fun get(id: String) = requireNotNull(nodes[id]) { "Node dialog $id tidak ada" }

    fun validate(paths: Set<String>): List<String> {
        val problems = mutableListOf<String>()
        if (start !in nodes) problems += "start $start tidak ada"
        nodes.values.forEach { n ->
            val exits = listOfNotNull(n.next, n.path).size + if (n.choices.isNotEmpty()) 1 else 0
            if (exits != 1) problems += "${n.id}: harus punya tepat satu dari next/choices/path"
            (listOfNotNull(n.next) + n.choices.map { it.next }).filter { it !in nodes }.forEach { problems += "${n.id}: next $it hilang" }
            n.path?.let { if (it !in paths) problems += "${n.id}: jalur $it tidak dikenal" }
            if (n.speaker !in setOf("burung-pos", "penjaga")) problems += "${n.id}: speaker ${n.speaker} tidak dikenal"
        }
        val seen = mutableSetOf<String>()
        val stack = ArrayDeque(listOf(start))
        while (stack.isNotEmpty()) {
            val id = stack.removeLast()
            val n = nodes[id] ?: continue
            if (!seen.add(id)) continue
            listOfNotNull(n.next).plus(n.choices.map { it.next }).forEach(stack::addLast)
        }
        (nodes.keys - seen).forEach { problems += "$it: tidak terjangkau" }
        if (seen.none { nodes[it]?.path != null }) problems += "dialog tanpa akhir path"
        return problems
    }

    companion object {
        fun parse(json: String, vars: Map<String, String> = emptyMap()): DialogueGraph {
            val root = JSONObject(json)
            require(root.getInt("schemaVersion") == 1)
            val nodesJson = root.getJSONObject("nodes")
            fun fill(s: String) = vars.entries.fold(s) { acc, (k, v) -> acc.replace("{$k}", v) }
            val nodes = nodesJson.keys().asSequence().associateWith { key ->
                val o = nodesJson.getJSONObject(key)
                val ch = o.optJSONArray("choices")
                DialogueNode(key, o.getString("speaker"), o.optString("portrait", "idle"), fill(o.getString("text")),
                    o.optString("next").ifBlank { null },
                    if (ch == null) emptyList() else List(ch.length()) { ch.getJSONObject(it).let { c -> DialogueChoice(fill(c.getString("label")), c.getString("next")) } },
                    o.optString("path").ifBlank { null })
            }
            return DialogueGraph(root.getString("id"), root.getString("start"), nodes)
        }
    }
}

/** Walks a graph. Immutable so Compose can hold it in state. */
data class DialogueRunner(val graph: DialogueGraph, val current: String = graph.start, val log: List<String> = emptyList()) {
    val node get() = graph[current]
    val done get() = node.path != null
    fun advance(): DialogueRunner = node.next?.let { copy(current = it, log = log + current) } ?: this
    fun choose(i: Int): DialogueRunner = copy(current = node.choices[i].next, log = log + current)
    /** Skip to the first decision (choices) or the ending, whichever comes first. */
    fun skip(): DialogueRunner {
        var r = this
        repeat(graph.nodes.size) { if (r.node.next == null) return r; r = r.advance() }
        return r
    }
}
