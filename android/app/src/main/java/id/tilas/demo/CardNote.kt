package id.tilas.demo

/** The player's own line on the back of a postcard. */
object CardNote {
    const val MAX = 140
    /** Trims, folds runs of whitespace and newlines into single spaces, caps at [MAX]; blank clears the note. */
    fun clean(raw: String): String? = raw.trim().replace(Regex("""\s+"""), " ").take(MAX).trimEnd().ifEmpty { null }
}
