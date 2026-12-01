package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class DialogueTest {
    private val ok = """{"schemaVersion":1,"id":"t","start":"a","nodes":{
        "a":{"speaker":"burung-pos","text":"Halo {place}","next":"b"},
        "b":{"speaker":"penjaga","text":"Pilih","choices":[{"label":"Kata","next":"k"},{"label":"Bentuk","next":"f"}]},
        "k":{"speaker":"penjaga","text":"Kata","path":"aksara"},
        "f":{"speaker":"penjaga","text":"Bentuk","path":"pilar"}}}"""

    @Test fun validGraphHasNoProblemsAndFillsVariables() {
        val g = DialogueGraph.parse(ok, mapOf("place" to "Tugu"))
        assertEquals(emptyList<String>(), g.validate(setOf("aksara", "pilar")))
        assertEquals("Halo Tugu", g["a"].text)
    }

    @Test fun runnerAdvancesChoosesAndEndsOnPath() {
        val r = DialogueRunner(DialogueGraph.parse(ok)).advance()
        assertEquals("b", r.current)
        assertFalse(r.done)
        val end = r.choose(1)
        assertTrue(end.done); assertEquals("pilar", end.node.path); assertEquals(listOf("a", "b"), end.log)
    }

    @Test fun skipStopsAtTheFirstDecision() {
        assertEquals("b", DialogueRunner(DialogueGraph.parse(ok)).skip().current)
    }

    @Test fun validatorFindsBrokenGraphs() {
        val bad = """{"schemaVersion":1,"id":"t","start":"a","nodes":{
            "a":{"speaker":"burung-pos","text":"x","next":"missing"},
            "o":{"speaker":"tokoh-nyata","text":"y","path":"rahasia"}}}"""
        val p = DialogueGraph.parse(bad).validate(setOf("aksara"))
        assertTrue(p.any { "next missing hilang" in it })
        assertTrue(p.any { "o: tidak terjangkau" in it })
        assertTrue(p.any { "jalur rahasia" in it })
        assertTrue(p.any { "speaker tokoh-nyata" in it })
        assertTrue(p.any { "tanpa akhir path" in it })
    }
}
