package id.tilas.demo

enum class Phase { MAP, ARRIVED, ENVELOPE, OBSERVE, STAMP, CARD }

object GameRules {
    fun variant(roll: Int): String = when (roll) {
        1, 2 -> "Terbalik + panah"
        3, 4 -> "Rapi"
        5, 6 -> "Sayap"
        else -> error("Dadu harus 1–6")
    }
    fun requirePhase(actual: String, expected: Phase) {
        check(actual == expected.name) { "Aksi tidak sesuai tahap surat" }
    }
}
