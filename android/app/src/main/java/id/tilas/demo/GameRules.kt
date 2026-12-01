package id.tilas.demo

enum class Phase { MAP, ARRIVED, ENVELOPE, OBSERVE, STAMP, CARD }

object GameRules {
    /** Observation paths across all chapter templates. */
    val PATHS = setOf("aksara", "pilar", "arus", "tepian")
    /** Stamp variants from the lowest to the highest roll band, index-aligned with [TIERS]. */
    val VARIANTS = listOf("Terbalik + panah", "Rapi", "Sayap")
    val TIERS = listOf("Perunggu", "Perak", "Emas")

    fun variant(roll: Int): String {
        require(roll in 1..6) { "Dadu harus 1–6" }
        return VARIANTS[(roll - 1) / 2]
    }
    /** Photo bonus is at most +1 and the result never exceeds 6. */
    fun finalRoll(base: Int, bonus: Int): Int { require(base in 1..6 && bonus in 0..1); return minOf(6, base + bonus) }
    fun tier(variant: String): String = TIERS[VARIANTS.indexOf(variant).also { require(it >= 0) { "Varian cap tidak dikenal" } }]
    fun requirePhase(actual: String, expected: Phase) {
        check(actual == expected.name) { "Aksi tidak sesuai tahap surat" }
    }
}
