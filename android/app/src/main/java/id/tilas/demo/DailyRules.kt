package id.tilas.demo

import java.time.LocalDate
import kotlin.random.Random

/** One daily letter target; a null [sector] asks the player to capture the landmark. */
data class DailyPick(val placeId: String, val sector: Int?)

/** Deterministic daily selection of three letter targets from the date and capture state. */
object DailyLetters {
    const val COUNT = 3

    fun pick(
        date: LocalDate,
        catalog: List<String>,
        captured: Set<String>,
        sectors: Map<String, Set<Int>>,
    ): List<DailyPick> {
        if (catalog.isEmpty()) return emptyList()
        val rng = Random(date.toEpochDay())
        val picks = mutableListOf<DailyPick>()
        val pickedIds = mutableSetOf<String>()

        val gaps = catalog.filter { it in captured && (sectors[it]?.size ?: 0) < ViewSector.COUNT }.shuffled(rng)
        for (id in gaps) {
            if (picks.size >= COUNT) break
            if (!pickedIds.add(id)) continue
            val done = sectors[id] ?: emptySet()
            val missing = (0 until ViewSector.COUNT).filter { s -> s !in done }
            picks.add(DailyPick(id, missing.random(rng)))
        }

        if (picks.size < COUNT) {
            val uncaptured = catalog.filter { it !in captured }.shuffled(rng)
            for (id in uncaptured) {
                if (picks.size >= COUNT) break
                if (pickedIds.add(id)) picks.add(DailyPick(id, null))
            }
        }

        if (picks.size < COUNT) {
            val revisit = catalog.filter { it in captured && it !in pickedIds }.shuffled(rng)
            for (id in revisit) {
                if (picks.size >= COUNT) break
                if (pickedIds.add(id)) picks.add(DailyPick(id, rng.nextInt(ViewSector.COUNT)))
            }
        }

        return picks
    }
}

/** Consecutive-day streak of completed daily letters and its milestone thresholds. */
object RantaiPos {
    val MILESTONES = listOf(3, 7, 30)

    fun length(completedDays: Set<LocalDate>, today: LocalDate): Int {
        var day = when {
            today in completedDays -> today
            today.minusDays(1) in completedDays -> today.minusDays(1)
            else -> return 0
        }
        var count = 0
        while (day in completedDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun nextMilestone(length: Int): Int? = MILESTONES.firstOrNull { it > length }

    fun best(completedDays: Set<LocalDate>): Int {
        var longest = 0
        for (day in completedDays) {
            if (day.minusDays(1) in completedDays) continue
            var run = 0
            var cur = day
            while (cur in completedDays) {
                run++
                cur = cur.plusDays(1)
            }
            if (run > longest) longest = run
        }
        return longest
    }
}

/** Re-roll rule for upgrading a landmark's stamp variant on a strictly higher 1d6 tier. */
object TeraUlang {
    fun upgrade(currentVariant: String, roll: Int): String? {
        val next = GameRules.variant(roll)
        val currentIndex = GameRules.VARIANTS.indexOf(currentVariant)
        require(currentIndex >= 0) { "Varian cap tidak dikenal" }
        return if (GameRules.VARIANTS.indexOf(next) > currentIndex) next else null
    }
}
