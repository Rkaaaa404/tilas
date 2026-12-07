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

    @Test fun answerPagesBlankAndShort() {
        assertEquals(emptyList<String>(), AskRules.answerPages(""))
        assertEquals(emptyList<String>(), AskRules.answerPages("   \n\t  "))
        assertEquals(listOf("Diresmikan pada 1952."), AskRules.answerPages("  Diresmikan   pada 1952.  "))
    }

    @Test fun answerPagesKeepsOneSentencePerPage() {
        val text = "Kalimat satu. Kalimat dua! Kalimat tiga?"
        assertEquals(
            listOf("Kalimat satu.", "Kalimat dua!", "Kalimat tiga?"),
            AskRules.answerPages(text)
        )
    }

    @Test fun answerPagesDoesNotSplitBeforeLowercaseAfterEllipsis() {
        val text = "Sebentar… kabutnya kusibak dulu."
        assertEquals(listOf(text), AskRules.answerPages(text))
    }

    @Test fun answerPagesRespectsInitialsAndAbbreviations() {
        val text = "Masjid? Bukan. Gedung ini dibangun oleh K.H. Mas Mansyur di Jl. Pahlawan No. 5 pada 1952."
        assertEquals(
            listOf(
                "Masjid?",
                "Bukan.",
                "Gedung ini dibangun oleh K.H. Mas Mansyur di Jl. Pahlawan No. 5 pada 1952."
            ),
            AskRules.answerPages(text)
        )
    }

    @Test fun answerPagesNeverSplitsDecimalComma() {
        val text = "Tingginya 41,15 meter."
        assertEquals(listOf(text), AskRules.answerPages(text))
        val tight = AskRules.answerPages(text, maxChars = 16)
        assertEquals(listOf("Tingginya 41,15", "meter."), tight)
        assertTrue(tight.none { it.endsWith("41,") })
    }

    @Test fun answerPagesSplitsLongSentenceOnlyAtClauses() {
        val text = "Bangunan tua di sudut kota ini menyimpan banyak kisah perjuangan warga, mulai dari rapat rahasia para pemuda, pengiriman surat penting lintas kecamatan, hingga perayaan kemerdekaan yang meriah di halaman depan, sehingga selalu ramai dikunjungi pelancong sampai hari ini."
        assertTrue("Expected ~250+ chars, got ${text.length}", text.length >= 240)

        val pages = AskRules.answerPages(text)
        assertTrue("Expected multiple pages", pages.size > 1)
        assertTrue(pages.all { it.length <= 160 && it.isNotBlank() && it == it.trim() })
        assertTrue(pages.dropLast(1).all { it.endsWith(",") })
        assertEquals(text, pages.joinToString(" "))
    }

    @Test fun answerPagesFallsBackToSpaceOrHardBreak() {
        val noPunct = "satu dua tiga empat lima enam"
        val wordBroken = AskRules.answerPages(noPunct, maxChars = 12)
        assertEquals(listOf("satu dua", "tiga empat", "lima enam"), wordBroken)
        assertTrue(wordBroken.all { it.length <= 12 && it.isNotBlank() && it == it.trim() })
        assertEquals(noPunct, wordBroken.joinToString(" "))

        val noSpace = "abcdefghijklmnopqrstuvwxyz"
        val hardBroken = AskRules.answerPages(noSpace, maxChars = 10)
        assertEquals(listOf("abcdefghij", "klmnopqrst", "uvwxyz"), hardBroken)
    }

    @Test fun answerPagesPreservesLongIndonesianAnswer() {
        val raw = """
            Tugu Pahlawan berdiri di Jl. Pahlawan, pusat Kota Surabaya, untuk mengenang keberanian arek-arek Suroboyo dalam Pertempuran 10 November 1945.
            Monumen ini dibangun di atas lahan bekas gedung Kempeitai yang hancur saat perang.   Tingginya mencapai 41,15 meter dengan bentuk paku terbalik yang khas!
            Tahukah kamu bahwa di bawah taman terdapat Museum Sepuluh Nopember? Di sana tersimpan rekaman pidato Bung Tomo, foto lama, serta benda peninggalan para pejuang dari berbagai penjuru kota, dan setiap ruangan menata ceritanya dengan sangat rapi agar pengunjung mudah memahaminya.
            Setiap tahun warga berkumpul di sini untuk mengenang jasa para pahlawan kota.
        """.trimIndent()
        val expected = raw.trim().replace(Regex("\\s+"), " ")
        assertTrue("Expected ~500+ chars, got ${expected.length}", expected.length >= 480)

        val pages = AskRules.answerPages(raw)
        assertTrue("Expected multiple pages", pages.size > 1)
        assertTrue(pages.all { it.isNotBlank() && it == it.trim() && it.length <= 160 })
        assertTrue(
            "Every page should end with sentence/clause punctuation: $pages",
            pages.all { it.last() in ".!?…," }
        )
        assertEquals(expected, pages.joinToString(" "))
    }
}
