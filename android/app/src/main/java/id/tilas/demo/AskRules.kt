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
}
