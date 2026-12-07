package id.tilas.demo

/** One web source behind a grounded answer. The uri is Google's redirect link, opened in the browser. */
data class AskSource(val title: String, val uri: String)

/** One question in Tanya Penjaga. [local] = the offline line, which does not use up a question. */
data class AskTurn(val question: String, val answer: String, val sources: List<AskSource> = emptyList(),
                   val suggestionHtml: String = "", val local: Boolean = false)

/** Tanya Penjaga at one landmark visit, kept in memory (ADR-0007); the Worker's rate limit is the real cap. */
data class AskState(val turns: List<AskTurn> = emptyList(), val pending: String? = null) {
    val remaining: Int get() = AskRules.remaining(turns.count { !it.local })
}

/** Tanya Penjaga rules shared by the app and (mirrored) the Worker in worker/src/ask.ts. Pure. */
object AskRules {
    const val MAX_PER_VISIT = 3
    const val MIN_CHARS = 3
    const val MAX_CHARS = 200
    const val TOO_SHORT = "Pertanyaannya terlalu pendek."
    const val TOO_LONG = "Pertanyaannya terlalu panjang (maksimal $MAX_CHARS huruf)."
    const val NO_LINKS = "Tanpa tautan ya, cukup pertanyaannya."
    private val URL_LIKE = Regex("https?://|www\\.", RegexOption.IGNORE_CASE)
    private val WHITESPACE = Regex("\\s+")
    private val CLAUSE_BREAK = Regex("(?<=[,;:]| [—–]) ")
    private const val SENTENCE_PUNCT = ".!?…"
    private const val OPENING_PUNCT = "\"'“‘([«"
    private const val CLOSING_PUNCT = "\"'”’)]»"
    private val ABBREVIATIONS = setOf(
        "jl", "no", "dr", "drs", "prof", "st", "sdr", "kh", "hj",
        "ir", "tn", "ny", "kec", "kel", "kab", "rt", "rw", "tgl", "th"
    )

    /** Null when the question may be sent; otherwise the reason, shown under the text field. */
    fun problem(raw: String): String? {
        val q = raw.trim()
        return when {
            q.length < MIN_CHARS || q.any { it.isISOControl() } -> TOO_SHORT
            q.length > MAX_CHARS -> TOO_LONG
            URL_LIKE.containsMatchIn(q) -> NO_LINKS
            else -> null
        }
    }

    fun remaining(asked: Int) = (MAX_PER_VISIT - asked).coerceAtLeast(0)

    /** Shown when the Worker can't be reached or refuses: our own blurb, never invented facts. */
    fun fallback(penjaga: Boolean, blurb: String) =
        if (penjaga) "Kabut terlalu tebal, suaraku tak sampai ke sana. Yang masih kuingat: $blurb"
        else "Waduh, sinyal kabutnya putus! Catatan di tasku cuma bilang: $blurb"

    fun examples(category: String): List<String> = when (category) {
        "monumen" -> listOf("Untuk mengenang apa tempat ini dibangun?", "Sejak kapan tempat ini berdiri?", "Apa yang menarik dilihat di sini?")
        "pasar" -> listOf("Sejak kapan pasar ini ada?", "Apa yang khas dijual di pasar ini?", "Kenapa pasar ini ramai?")
        "museum" -> listOf("Koleksi apa yang paling terkenal di sini?", "Sejak kapan museum ini dibuka?", "Dulu gedung ini dipakai untuk apa?")
        "taman", "air" -> listOf("Sejak kapan tempat ini ada?", "Apa yang khas dari tempat ini?", "Kenapa tempat ini penting untuk Surabaya?")
        "gedung", "stasiun", "jembatan" -> listOf("Siapa yang membangun tempat ini?", "Dulu tempat ini dipakai untuk apa?", "Apa yang berubah dari dulu sampai sekarang?")
        else -> listOf("Apa cerita di balik tempat ini?", "Sejak kapan tempat ini ada?", "Apa yang menarik dilihat di sini?")
    }

    /** Splits an answer into dialogue pages: one sentence per page, breaking long sentences at clauses. */
    fun answerPages(text: String, maxChars: Int = 160): List<String> {
        val clean = text.trim().replace(WHITESPACE, " ")
        if (clean.isEmpty()) return emptyList()
        val limit = maxChars.coerceAtLeast(1)

        val pages = mutableListOf<String>()
        for (sentence in splitSentences(clean)) {
            if (sentence.length <= limit) {
                pages += sentence
                continue
            }
            var current = ""
            fun flush() {
                if (current.isNotEmpty()) {
                    pages += current
                    current = ""
                }
            }
            for (clause in sentence.split(CLAUSE_BREAK)) {
                if (clause.isEmpty()) continue
                if (current.isNotEmpty() && current.length + 1 + clause.length <= limit) {
                    current = "$current $clause"
                } else {
                    flush()
                    var rem = clause
                    while (rem.length > limit) {
                        val cut = rem.lastIndexOf(' ', limit)
                        if (cut > 0) {
                            pages += rem.substring(0, cut)
                            rem = rem.substring(cut + 1)
                        } else {
                            pages += rem.substring(0, limit)
                            rem = rem.substring(limit)
                        }
                    }
                    current = rem
                }
            }
            flush()
        }
        return pages
    }

    private fun splitSentences(clean: String): List<String> {
        val sentences = mutableListOf<String>()
        var start = 0
        for (i in 1 until clean.lastIndex) {
            if (clean[i] != ' ') continue
            val next = clean[i + 1]
            if (!next.isUpperCase() && !next.isDigit() && next !in OPENING_PUNCT) continue
            var pEnd = i - 1
            while (pEnd >= start && clean[pEnd] in CLOSING_PUNCT) pEnd--
            if (pEnd < start || clean[pEnd] !in SENTENCE_PUNCT) continue
            var pStart = pEnd
            while (pStart > start && clean[pStart - 1] in SENTENCE_PUNCT) pStart--
            if (pStart == pEnd && clean[pEnd] == '.') {
                var wStart = pStart
                while (wStart > start && clean[wStart - 1].isLetter()) wStart--
                val word = clean.substring(wStart, pStart)
                if (word.length == 1 || word.lowercase() in ABBREVIATIONS) continue
            }
            sentences += clean.substring(start, i)
            start = i + 1
        }
        sentences += clean.substring(start)
        return sentences
    }
}
