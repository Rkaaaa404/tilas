package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressionRulesTest {
    private fun landmark(id: String, category: LandmarkCategory, chapterId: String) = Landmark(
        id = id,
        name = id,
        point = GeoPoint(-7.25, 112.75),
        radiusM = 50.0,
        kecamatanId = "genteng",
        category = category,
        keeperId = null,
        dialogueId = "dlg-$id",
        chapterId = chapterId,
        blurb = "",
        accessNote = "",
        sources = listOf("test"),
    )

    @Test fun rankOfCoversAllThresholdsAndNegativeXp() {
        assertEquals(Rank.PENGANTAR, Rank.of(-5))
        assertEquals(Rank.PENGANTAR, Rank.of(0))
        assertEquals(Rank.PENGANTAR, Rank.of(499))
        assertEquals(Rank.KURIR, Rank.of(500))
        assertEquals(Rank.KURIR, Rank.of(1999))
        assertEquals(Rank.JURU_POS, Rank.of(2000))
        assertEquals(Rank.JURU_POS, Rank.of(5999))
        assertEquals(Rank.KEPALA_POS, Rank.of(6000))
        assertEquals(Rank.KEPALA_POS, Rank.of(14999))
        assertEquals(Rank.PENJAGA_ARSIP, Rank.of(15000))
        assertEquals(Rank.PENJAGA_ARSIP, Rank.of(1_000_000))
    }

    @Test fun rankProgressMidTierAndTopRank() {
        val mid = RankProgress.of(1250)
        assertEquals(1250, mid.xp)
        assertEquals(Rank.KURIR, mid.rank)
        assertEquals(Rank.JURU_POS, mid.next)
        assertEquals(750, mid.into)
        assertEquals(1500, mid.span)
        assertEquals(0.5f, mid.fraction, 1e-6f)

        val top = RankProgress.of(20000)
        assertEquals(20000, top.xp)
        assertEquals(Rank.PENJAGA_ARSIP, top.rank)
        assertNull(top.next)
        assertEquals(5000, top.into)
        assertNull(top.span)
        assertEquals(1f, top.fraction, 1e-6f)

        val neg = RankProgress.of(-5)
        assertEquals(Rank.PENGANTAR, neg.rank)
        assertEquals(0f, neg.fraction, 1e-6f)
    }

    @Test fun xpTotalComputesBreakdownStreakBonusesAndRejectsNegatives() {
        assertEquals(
            1750,
            Xp.total(captures = 4, sides = 10, dailyDone = 3, fullCircles = 1, setsDone = 2, bestStreak = 7),
        )
        assertEquals(0, Xp.total(0, 0, 0, 0, 0, bestStreak = 2))
        assertEquals(50, Xp.total(0, 0, 0, 0, 0, bestStreak = 3))
        assertEquals(700, Xp.total(0, 0, 0, 0, 0, bestStreak = 30))
        assertEquals(0, Xp.total(0, 0, 0, 0, 0, 0))

        assertThrows(IllegalArgumentException::class.java) { Xp.total(-1, 0, 0, 0, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { Xp.total(0, -1, 0, 0, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { Xp.total(0, 0, -1, 0, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { Xp.total(0, 0, 0, -1, 0, 0) }
        assertThrows(IllegalArgumentException::class.java) { Xp.total(0, 0, 0, 0, -1, 0) }
        assertThrows(IllegalArgumentException::class.java) { Xp.total(0, 0, 0, 0, 0, -1) }
    }

    @Test fun rantaiPosBestFindsLongestConsecutiveRun() {
        assertEquals(0, RantaiPos.best(emptySet()))
        assertEquals(1, RantaiPos.best(setOf(LocalDate.of(2026, 12, 10))))

        val days = linkedSetOf(
            LocalDate.of(2026, 12, 6),
            LocalDate.of(2026, 12, 2),
            LocalDate.of(2026, 12, 5),
            LocalDate.of(2026, 12, 3),
            LocalDate.of(2026, 12, 1),
        )
        assertEquals(3, RantaiPos.best(days))
    }

    @Test fun koleksiSetsOrderingDoneAndCount() {
        val list = listOf(
            landmark("m1", LandmarkCategory.monumen, "a"),
            landmark("m2", LandmarkCategory.monumen, "a"),
            landmark("t1", LandmarkCategory.taman, "b"),
            landmark("m3", LandmarkCategory.monumen, "b"),
        )
        val titles = mapOf("a" to "Bab A", "b" to "Bab B")
        val sets = Koleksi.sets(list) { titles.getValue(it) }

        assertEquals(
            listOf(
                KoleksiSet("kategori:monumen", SetKind.KATEGORI, "Monumen", listOf("m1", "m2", "m3")),
                KoleksiSet("kategori:taman", SetKind.KATEGORI, "Taman", listOf("t1")),
                KoleksiSet("bab:a", SetKind.BAB, "Bab A", listOf("m1", "m2")),
                KoleksiSet("bab:b", SetKind.BAB, "Bab B", listOf("t1", "m3")),
            ),
            sets,
        )

        val captured = setOf("m1", "m2", "t1")
        assertEquals(listOf("kategori:taman", "bab:a"), Koleksi.done(sets, captured).map { it.id })
        assertEquals(2, Koleksi.count(sets[0], captured))
        assertEquals(1, Koleksi.count(sets[1], captured))
        assertEquals(2, Koleksi.count(sets[2], captured))
        assertEquals(1, Koleksi.count(sets[3], captured))

        val emptySet = KoleksiSet("kategori:empty", SetKind.KATEGORI, "Empty", emptyList())
        assertTrue(Koleksi.done(listOf(emptySet), captured).isEmpty())
    }

    @Test fun koleksiCategoryTitlesCoversEveryLandmarkCategory() {
        for (cat in LandmarkCategory.entries) {
            assertTrue("Missing CATEGORY_TITLES entry for $cat", cat in Koleksi.CATEGORY_TITLES)
            assertTrue("Blank title for $cat", Koleksi.CATEGORY_TITLES.getValue(cat).isNotBlank())
        }
    }

    @Test fun gameStateDerivesXpRankAndKoleksiDone() {
        val placeId = "tugu-pahlawan"
        val today = LocalDate.of(2026, 12, 12)
        val card = CapturedCard(
            card = Postcard(
                id = "c1",
                encounterId = "e1",
                mode = "demo",
                chapterId = "suara-tertinggal",
                path = "a",
                stampVariant = GameRules.VARIANTS.first(),
                evidenceKind = "photo",
                observation = "detail",
                createdAt = 1000L,
            ),
            placeId = placeId,
            roll = 4,
        )
        fun view(id: String, sector: Int) = SurveyView(
            id = id,
            placeId = placeId,
            sector = sector,
            photoPath = "views/$id.jpg",
            lat = -7.245,
            lon = 112.738,
            accuracyM = 5.0,
            azimuthDeg = sector * 45.0,
            pitchDeg = 0.0,
            rollDeg = 0.0,
            headingAccuracy = 3,
            headingSource = "compass",
            focalLengthMm = null,
            sensorWidthMm = null,
            sensorHeightMm = null,
            imageW = 800,
            imageH = 600,
            takenAt = 2000L + sector,
        )
        val dailyLetter = DailyLetter(
            date = today.toString(),
            slot = 0,
            placeId = placeId,
            sector = 0,
            createdAt = 1000L,
            completedAt = 3000L,
        )
        val set = KoleksiSet("kategori:monumen", SetKind.KATEGORI, "Monumen", listOf(placeId))

        val state = GameState(
            loaded = true,
            captured = listOf(card),
            views = listOf(view("v0", 0), view("v1", 1)),
            daily = listOf(dailyLetter),
            today = today,
            koleksiSets = listOf(set),
        )

        assertEquals(1, state.bestStreak)
        assertEquals(listOf(set), state.koleksiDone)
        assertEquals(410, state.xp)
        assertEquals(Rank.PENGANTAR, state.rankProgress.rank)
    }
}
