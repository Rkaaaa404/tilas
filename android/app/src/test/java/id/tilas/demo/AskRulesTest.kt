package id.tilas.demo

import id.tilas.demo.net.AskApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AskRulesTest {
    @Test fun normalQuestionsPassTrimmed() {
        assertNull(AskRules.problem("  Kapan tugu ini dibangun?  "))
    }

    @Test fun refusesWhatTheWorkerWouldRefuse() {
        assertEquals(AskRules.TOO_SHORT, AskRules.problem(" ab "))
        assertEquals(AskRules.TOO_LONG, AskRules.problem("a".repeat(201)))
        assertEquals(AskRules.NO_LINKS, AskRules.problem("lihat https://x.id"))
        assertEquals(AskRules.NO_LINKS, AskRules.problem("buka www.contoh.id"))
        assertEquals(AskRules.TOO_SHORT, AskRules.problem("halo\u0007"))
    }

    @Test fun threeQuestionsPerVisitAndNeverNegative() {
        assertEquals(3, AskRules.remaining(0))
        assertEquals(1, AskRules.remaining(2))
        assertEquals(0, AskRules.remaining(5))
    }

    @Test fun fallbackSpeaksInCharacterFromOurOwnBlurb() {
        val penjaga = AskRules.fallback(penjaga = true, blurb = "Tugu peringatan perjuangan.")
        assertTrue(penjaga, penjaga.contains("Tugu peringatan perjuangan."))
        assertTrue(AskRules.fallback(penjaga = false, blurb = "Pasar warga.").contains("Pasar warga."))
    }

    @Test fun examplesFitTheCategory() {
        assertEquals(3, AskRules.examples("monumen").size)
        assertTrue(AskRules.examples("pasar").any { "pasar" in it.lowercase() })
        assertEquals(3, AskRules.examples("kategori-baru").size)
    }

    @Test fun parsesTheWorkerReply() {
        val r = AskApi.parse("""{"answer":"Diresmikan 1952.","speaker":"penjaga","sources":[{"title":"surabaya.go.id","uri":"https://v.example/a"},{"title":"x","uri":"http://unsafe"}],"searchSuggestionHtml":"<div>chip</div>"}""")
        assertEquals("Diresmikan 1952.", r.answer)
        assertEquals(listOf(AskSource("surabaya.go.id", "https://v.example/a")), r.sources)
        assertEquals("<div>chip</div>", r.suggestionHtml)
    }
}
