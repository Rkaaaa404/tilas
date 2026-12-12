package id.tilas.demo

/** Derived XP totals from existing player records; never stored separately. */
object Xp {
    const val CAPTURE = 100
    const val SIDE = 30
    const val DAILY = 50
    const val FULL_CIRCLE = 300
    const val SET = 200
    val STREAK_BONUS = mapOf(3 to 50, 7 to 150, 30 to 500)

    fun total(
        captures: Int,
        sides: Int,
        dailyDone: Int,
        fullCircles: Int,
        setsDone: Int,
        bestStreak: Int,
    ): Int {
        require(
            captures >= 0 && sides >= 0 && dailyDone >= 0 &&
                fullCircles >= 0 && setsDone >= 0 && bestStreak >= 0,
        ) { "Input XP tidak boleh negatif" }
        val streakBonus = STREAK_BONUS.entries.sumOf { (days, bonus) ->
            if (bestStreak >= days) bonus else 0
        }
        return CAPTURE * captures +
            SIDE * sides +
            DAILY * dailyDone +
            FULL_CIRCLE * fullCircles +
            SET * setsDone +
            streakBonus
    }
}

/** Five postal ranks ("Pangkat Lelana") ordered by minimum XP. */
enum class Rank(val title: String, val minXp: Int) {
    PENGANTAR("Pengantar", 0),
    KURIR("Kurir", 500),
    JURU_POS("Juru Pos", 2000),
    KEPALA_POS("Kepala Pos", 6000),
    PENJAGA_ARSIP("Penjaga Arsip", 15000);

    companion object {
        fun of(xp: Int): Rank = entries.lastOrNull { xp >= it.minXp } ?: PENGANTAR
    }
}

/** Progress within the current [Rank] toward [next] (null at the top rank). */
data class RankProgress(
    val xp: Int,
    val rank: Rank,
    val next: Rank?,
    val into: Int,
    val span: Int?,
) {
    val fraction: Float
        get() = if (span == null || span <= 0) 1f else (into.toFloat() / span).coerceIn(0f, 1f)

    companion object {
        fun of(xp: Int): RankProgress {
            val rank = Rank.of(xp)
            val next = Rank.entries.getOrNull(rank.ordinal + 1)
            return RankProgress(
                xp = xp,
                rank = rank,
                next = next,
                into = xp - rank.minXp,
                span = next?.let { it.minXp - rank.minXp },
            )
        }
    }
}

enum class SetKind { KATEGORI, BAB }

data class KoleksiSet(
    val id: String,
    val kind: SetKind,
    val title: String,
    val landmarkIds: List<String>,
)

/** Collection sets ("Koleksi") derived from landmark categories and story chapters. */
object Koleksi {
    val CATEGORY_TITLES: Map<LandmarkCategory, String> = mapOf(
        LandmarkCategory.monumen to "Monumen",
        LandmarkCategory.museum to "Museum",
        LandmarkCategory.gedung to "Gedung Bersejarah",
        LandmarkCategory.jembatan to "Jembatan",
        LandmarkCategory.taman to "Taman",
        LandmarkCategory.kapal to "Kapal",
        LandmarkCategory.stasiun to "Stasiun",
        LandmarkCategory.stadion to "Stadion",
        LandmarkCategory.pasar to "Pasar",
        LandmarkCategory.air to "Tepian Air",
        LandmarkCategory.menara to "Menara",
    )

    fun sets(landmarks: List<Landmark>, chapterTitle: (String) -> String): List<KoleksiSet> {
        val byCategory = landmarks.groupBy { it.category }
        val categorySets = LandmarkCategory.entries.mapNotNull { cat ->
            val ids = byCategory[cat]?.map { it.id } ?: return@mapNotNull null
            KoleksiSet("kategori:${cat.name}", SetKind.KATEGORI, CATEGORY_TITLES.getValue(cat), ids)
        }
        val chapterSets = landmarks.groupBy { it.chapterId }.map { (chapterId, items) ->
            KoleksiSet("bab:$chapterId", SetKind.BAB, chapterTitle(chapterId), items.map { it.id })
        }
        return categorySets + chapterSets
    }

    fun done(sets: List<KoleksiSet>, captured: Set<String>): List<KoleksiSet> =
        sets.filter { it.landmarkIds.isNotEmpty() && it.landmarkIds.all { id -> id in captured } }

    fun count(set: KoleksiSet, captured: Set<String>): Int =
        set.landmarkIds.count { it in captured }
}
