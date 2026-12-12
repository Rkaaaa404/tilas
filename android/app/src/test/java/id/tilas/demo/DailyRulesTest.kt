package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyRulesTest {
    private val catalog = (0 until 44).map { "p%02d".format(it) }
    private val today = LocalDate.of(2026, 12, 10)

    @Test fun dailyLettersDeterministicAndVariesAcrossDates() {
        val captured = setOf("p00", "p01", "p02", "p03", "p04")
        val first = DailyLetters.pick(today, catalog, captured, emptyMap())
        val second = DailyLetters.pick(today, catalog, captured, emptyMap())
        assertEquals(first, second)

        val acrossTenDays = (0L until 10L)
            .map { DailyLetters.pick(today.plusDays(it), catalog, captured, emptyMap()) }
            .toSet()
        assertTrue("Expected at least 2 distinct daily picks over 10 days, got ${acrossTenDays.size}", acrossTenDays.size >= 2)
    }

    @Test fun dailyLettersPicksMissingSectorsForCapturedLandmarks() {
        val captured = setOf("p01", "p02", "p03", "p04")
        val sectors = mapOf("p01" to setOf(0, 1, 2))
        val picks = DailyLetters.pick(today, catalog, captured, sectors)

        assertEquals(DailyLetters.COUNT, picks.size)
        assertEquals(DailyLetters.COUNT, picks.map { it.placeId }.toSet().size)
        for (pick in picks) {
            assertTrue("Expected captured place, got ${pick.placeId}", pick.placeId in captured)
            assertNotNull("Expected non-null sector for ${pick.placeId}", pick.sector)
            assertTrue("Sector out of range: ${pick.sector}", pick.sector!! in 0 until ViewSector.COUNT)
            assertTrue("Picked already-done sector ${pick.sector} for ${pick.placeId}", pick.sector !in (sectors[pick.placeId] ?: emptySet()))
        }
    }

    @Test fun dailyLettersFillsRemainingWithUncapturedLandmarks() {
        val captured = setOf("p01")
        val sectors = mapOf("p01" to (0..6).toSet())
        val picks = DailyLetters.pick(today, catalog, captured, sectors)

        assertEquals(DailyLetters.COUNT, picks.size)
        assertEquals(DailyLetters.COUNT, picks.map { it.placeId }.toSet().size)

        val gapPicks = picks.filter { it.sector != null }
        val capturePicks = picks.filter { it.sector == null }
        assertEquals(listOf(DailyPick("p01", 7)), gapPicks)
        assertEquals(2, capturePicks.size)
        assertTrue(capturePicks.all { it.placeId !in captured && it.placeId in catalog })
    }

    @Test fun dailyLettersNothingCapturedPicksThreeUncaptured() {
        val picks = DailyLetters.pick(today, catalog, emptySet(), emptyMap())

        assertEquals(DailyLetters.COUNT, picks.size)
        assertEquals(DailyLetters.COUNT, picks.map { it.placeId }.toSet().size)
        assertTrue(picks.all { it.sector == null && it.placeId in catalog })
    }

    @Test fun dailyLettersAllCapturedAndCompletePicksRevisitSectors() {
        val allCaptured = catalog.toSet()
        val allSectors = catalog.associateWith { (0 until ViewSector.COUNT).toSet() }
        val picks = DailyLetters.pick(today, catalog, allCaptured, allSectors)

        assertEquals(DailyLetters.COUNT, picks.size)
        assertEquals(DailyLetters.COUNT, picks.map { it.placeId }.toSet().size)
        assertTrue(picks.all { it.placeId in catalog && it.sector != null && it.sector in 0 until ViewSector.COUNT })
    }

    @Test fun dailyLettersSmallAndEmptyCatalog() {
        val small = DailyLetters.pick(today, listOf("a", "b"), emptySet(), emptyMap())
        assertEquals(2, small.size)
        assertEquals(setOf("a", "b"), small.map { it.placeId }.toSet())
        assertTrue(small.all { it.sector == null })

        assertEquals(emptyList<DailyPick>(), DailyLetters.pick(today, emptyList(), setOf("a"), mapOf("a" to setOf(0))))
    }

    @Test fun dailyLettersIgnoresIdsOutsideCatalog() {
        val picks = DailyLetters.pick(
            today,
            listOf("a", "b"),
            captured = setOf("ghost1", "ghost2", "ghost3"),
            sectors = mapOf("ghost1" to setOf(0)),
        )
        assertEquals(2, picks.size)
        assertTrue(picks.all { it.placeId in setOf("a", "b") })
        assertTrue(picks.all { it.sector == null })
    }

    @Test fun rantaiPosStreakLengthAndMilestones() {
        assertEquals(0, RantaiPos.length(emptySet(), today))
        assertEquals(1, RantaiPos.length(setOf(today), today))
        assertEquals(2, RantaiPos.length(setOf(LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 8)), today))
        assertEquals(2, RantaiPos.length(setOf(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 7)), today))
        assertEquals(0, RantaiPos.length(setOf(LocalDate.of(2026, 12, 8)), today))

        assertEquals(3, RantaiPos.nextMilestone(0))
        assertEquals(7, RantaiPos.nextMilestone(3))
        assertEquals(7, RantaiPos.nextMilestone(6))
        assertEquals(30, RantaiPos.nextMilestone(7))
        assertNull(RantaiPos.nextMilestone(30))
    }

    @Test fun teraUlangUpgradesOnlyOnStrictlyHigherTier() {
        assertEquals("Sayap", TeraUlang.upgrade("Rapi", 5))
        assertNull(TeraUlang.upgrade("Rapi", 3))
        assertNull(TeraUlang.upgrade("Rapi", 1))
        assertEquals("Rapi", TeraUlang.upgrade("Terbalik + panah", 3))
        assertNull(TeraUlang.upgrade("Sayap", 6))

        assertThrows(IllegalArgumentException::class.java) { TeraUlang.upgrade("Rapi", 0) }
        assertThrows(IllegalArgumentException::class.java) { TeraUlang.upgrade("Rapi", 7) }
        assertThrows(IllegalArgumentException::class.java) { TeraUlang.upgrade("Tidak dikenal", 4) }
    }
}
