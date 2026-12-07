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
    fun tier(variant: String): String = TIERS[VARIANTS.indexOf(variant).also { require(it >= 0) { "Varian cap tidak dikenal" } }]
    fun requirePhase(actual: String, expected: Phase) {
        check(actual == expected.name) { "Aksi tidak sesuai tahap surat" }
    }
}
