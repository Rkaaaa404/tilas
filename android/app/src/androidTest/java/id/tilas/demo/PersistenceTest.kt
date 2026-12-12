package id.tilas.demo

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "test-persistence.db"
    private val content = DemoContent.load(context)
    private lateinit var db: TilasDatabase
    private lateinit var repo: GameRepository
    private var calls = 0
    private val tugu = "tugu-pahlawan"
    private fun reopen() {
        db = TilasDatabase.open(context, name)
        repo = GameRepository(db, content) { calls++; 6 }
    }
    @Before fun setup() { context.deleteDatabase(name); calls = 0; reopen() }
    @After fun cleanup() { db.close(); context.deleteDatabase(name) }
    private suspend fun arriveAndOpen(id: String = tugu) {
        repo.arrive(id, ArrivalStatus(unlocked = true))
        repo.openLetter(id)
    }
    private suspend fun capture(id: String, path: String): Postcard {
        arriveAndOpen(id); repo.choose(id, path); repo.useSketch(id); repo.roll(id); return repo.resolve(id)
    }

    @Test fun phasesAndCardSurviveDatabaseReopen() = runBlocking {
        repo.arrive(tugu, ArrivalStatus(unlocked = true)); repo.arrive(tugu, ArrivalStatus(unlocked = true))
        val id = db.game().encounter(tugu)!!.id
        db.close(); reopen()
        assertEquals(Phase.ARRIVED.name, db.game().encounter(tugu)!!.phase)
        arriveAndOpen(); repo.choose(tugu, "aksara"); repo.choose(tugu, "tepian")
        db.close(); reopen()
        assertEquals("tepian", db.game().encounter(tugu)!!.path)
        repo.useSketch(tugu)
        coroutineScope { (1..10).map { async { repo.roll(tugu) } }.awaitAll().forEach { assertEquals(6, it) } }
        assertEquals(1, calls)
        db.close(); reopen()
        assertEquals(6, repo.roll(tugu))
        assertEquals(1, calls)
        val card = repo.resolve(tugu)
        coroutineScope { (1..10).map { async { repo.resolve(tugu) } }.awaitAll().forEach { assertEquals(card, it) } }
        db.close(); reopen()
        assertEquals(listOf(card), repo.captured.first().map { it.card })
        assertEquals(tugu, repo.captured.first().single().placeId)
        assertEquals(id, db.game().encounter(tugu)!!.id)
        assertEquals(Phase.CARD.name, db.game().encounter(tugu)!!.phase)
        assertEquals("Sayap", card.stampVariant)
    }

    @Test fun cardNoteIsCleanedSurvivesReopenAndCanBeCleared() = runBlocking {
        val card = capture(tugu, "aksara")
        repo.saveNote(card.id, "  Ramai sore ini,\n ada lomba  ")
        db.close(); reopen()
        assertEquals("Ramai sore ini, ada lomba", repo.captured.first().single().card.note)
        repo.saveNote(card.id, "   ")
        assertNull(repo.captured.first().single().card.note)
    }

    @Test fun eachLandmarkHasItsOwnEncounterAndCapture() = runBlocking {
        capture(tugu, "aksara")
        // Same chapter template and path at another landmark must not collide (v1 had a unique (chapter, path) index).
        capture("kantor-gubernur", "aksara")
        capture("jembatan-merah", "aksara")
        val captured = repo.captured.first()
        assertEquals(setOf(tugu, "kantor-gubernur", "jembatan-merah"), captured.map { it.placeId }.toSet())
        val progress = Progress.of(content.regions, content.catalog, captured.associate { it.placeId to it.card.stampVariant }).associateBy { it.region.id }
        assertEquals(2, progress["bubutan"]!!.got); assertFalse(progress["bubutan"]!!.fogged)
        assertEquals(1, progress["krembangan"]!!.got)
        assertTrue(progress["genteng"]!!.fogged)
        assertNull(db.game().encounter("balai-pemuda"))
    }

    @Test fun everydayLandmarkCapturesThroughNeutralChapter() = runBlocking {
        val card = capture("infinits-park", "aksara")
        assertEquals("sudut-kota", card.chapterId)
        val progress = Progress.of(content.regions, content.catalog, mapOf("infinits-park" to card.stampVariant)).associateBy { it.region.id }
        assertFalse(progress["sukolilo"]!!.fogged)
    }

    @Test fun cannotResolveBeforeEvidenceAndRoll() = runBlocking {
        try { repo.resolve(tugu); fail("Resolve must reject a landmark without a letter") } catch (_: IllegalArgumentException) { }
        arriveAndOpen(); repo.choose(tugu, "aksara"); repo.useSketch(tugu)
        try { repo.resolve(tugu); fail("Resolve must reject missing roll") } catch (_: IllegalStateException) { }
        assertTrue(repo.captured.first().isEmpty())
    }

    @Test fun pathMustBelongToTheLandmarkChapter() = runBlocking {
        arriveAndOpen("jembatan-merah")
        try { repo.choose("jembatan-merah", "arus"); fail("Legend landmark has no Arus path") } catch (_: NoSuchElementException) { }
    }

    @Test fun separateDatabaseHasNoDemoProgress() = runBlocking {
        capture(tugu, "aksara")
        val isolated = TilasDatabase.open(context, "test-live-empty.db")
        try { assertTrue(isolated.game().observeEncounters().first().isEmpty()); assertTrue(isolated.game().observeCaptured().first().isEmpty()) }
        finally { isolated.close(); context.deleteDatabase("test-live-empty.db") }
    }

    @Test fun failedCompletionRollsBackCardInsert() = runBlocking {
        arriveAndOpen(); repo.choose(tugu, "aksara"); repo.useSketch(tugu); repo.roll(tugu)
        db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_resolution BEFORE UPDATE ON encounters WHEN NEW.phase = 'CARD' BEGIN SELECT RAISE(ABORT, 'simulated disk failure'); END")
        var failed = false
        try { repo.resolve(tugu) } catch (_: android.database.sqlite.SQLiteException) { failed = true }
        assertTrue(failed)
        assertTrue(repo.captured.first().isEmpty())
        assertEquals(Phase.STAMP.name, db.game().encounter(tugu)!!.phase)
        db.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_resolution")
        repo.resolve(tugu)
        assertEquals(1, repo.captured.first().size)
    }

    @Test fun arrivalPersistsAcrossRestartAndCannotBeSkipped() = runBlocking {
        try { repo.openLetter(tugu); fail("Arrival must be validated") } catch (_: IllegalArgumentException) { }
        try { repo.arrive(tugu, ArrivalStatus(count = 1)); fail("One fix is insufficient") } catch (_: IllegalStateException) { }
        repo.arrive(tugu, ArrivalStatus(count = 2, unlocked = true))
        db.close(); reopen()
        assertEquals(Phase.ARRIVED.name, db.game().encounter(tugu)!!.phase)
        repo.openLetter(tugu)
        assertEquals(Phase.ENVELOPE.name, db.game().encounter(tugu)!!.phase)
    }

    @Test fun clearPhotoIsKeptAndLeavesTheRollAlone() = runBlocking {
        arriveAndOpen(); repo.choose(tugu, "tepian")
        repo.usePhoto(tugu, PhotoVerdict(emptyList()), "/dev/null")
        val e = db.game().encounter(tugu)!!
        assertEquals("photo", e.evidenceKind)
        assertEquals(6, repo.roll(tugu))
        assertEquals("photo", repo.resolve(tugu).evidenceKind)
    }

    @Test fun unclearPhotoIsRefusedUntilRetaken() = runBlocking {
        db.close(); context.deleteDatabase(name)
        db = TilasDatabase.open(context, name); repo = GameRepository(db, content) { 3 }
        arriveAndOpen(); repo.choose(tugu, "tepian")
        try { repo.usePhoto(tugu, PhotoVerdict(listOf(PhotoCheck.BLURRY)), "/dev/null"); fail() } catch (_: IllegalArgumentException) {}
        assertEquals(Phase.OBSERVE.name, db.game().encounter(tugu)!!.phase)
        repo.usePhoto(tugu, PhotoVerdict(emptyList()), "/dev/null")
        assertEquals(3, repo.roll(tugu))
    }

    @Test fun viewsNeedACaptureSurviveReopenAndResetClearsThem() = runBlocking {
        val sample = NewView(4, "/x.jpg", 2048, 1536, ViewPose(10.0, 0.0, 0.0, 3, "compass"), LensInfo(4.2, 6.4, 4.8))
        val fix = PositionFix(GeoPoint(-7.2462, 112.7378), 8.0, 1L)
        try { repo.addView(tugu, sample, fix); fail("Uncaptured landmark must reject views") } catch (_: IllegalStateException) {}
        capture(tugu, "aksara")
        val first = repo.addView(tugu, sample, fix).view
        db.close(); reopen()
        val stored = repo.views.first().single()
        assertEquals(first.id, stored.id)
        assertEquals(4, stored.sector)
        assertEquals("compass", stored.headingSource)
        assertEquals(10.0, stored.azimuthDeg!!, 0.0)
        assertEquals(4.2, stored.focalLengthMm!!, 0.0)
        val noPose = repo.addView(tugu, NewView(1, "/y.jpg", 2048, 1536, pose = null), fix).view
        assertEquals("none", noPose.headingSource)
        assertEquals(2, repo.views.first().size)
        try { repo.addView(tugu, NewView(8, "/bad.jpg", 2048, 1536), fix); fail("Sector 8 must be rejected") } catch (_: IllegalArgumentException) {}
        repo.reset()
        assertTrue(repo.views.first().isEmpty())
    }

    @Test fun usePhotoRecordsFirstViewOnce() = runBlocking {
        arriveAndOpen(); repo.choose(tugu, "tepian")
        val fix = PositionFix(GeoPoint(-7.2462, 112.7378), 8.0, 1L)
        val firstView = NewView(2, "/v.jpg", 2048, 1536)
        repo.usePhoto(tugu, PhotoVerdict(emptyList()), "/p.jpg", fix, firstView)
        repo.usePhoto(tugu, PhotoVerdict(emptyList()), "/p.jpg", fix, firstView)
        val saved = repo.views.first().single()
        assertEquals(2, saved.sector)
        assertEquals("none", saved.headingSource)
    }

    @Test fun dailyLettersAreStableFinishOnCaptureAndGiveOneTeraUlang() = runBlocking {
        var day = LocalDate.of(2026, 12, 10)
        var nextRoll = 1
        val dailyRepo = GameRepository(db, content, today = { day }) { nextRoll }

        val first = dailyRepo.ensureDaily()
        assertEquals(3, first.size)
        assertEquals(first, dailyRepo.ensureDaily())
        assertTrue(first.all { it.sector == null })

        val slot0 = first[0]
        val date = slot0.date
        nextRoll = 3
        val path = content.chapter(content.landmark(slot0.placeId).chapterId).prompts.first().id
        dailyRepo.arrive(slot0.placeId, ArrivalStatus(unlocked = true))
        dailyRepo.openLetter(slot0.placeId)
        dailyRepo.choose(slot0.placeId, path)
        dailyRepo.useSketch(slot0.placeId)
        dailyRepo.roll(slot0.placeId)
        assertEquals("Rapi", dailyRepo.resolve(slot0.placeId).stampVariant)

        val afterCapture = dailyRepo.ensureDaily()
        assertNotNull(afterCapture[0].completedAt)
        assertNull(afterCapture[1].completedAt)
        assertNull(afterCapture[2].completedAt)

        try {
            dailyRepo.teraUlang(date, 1)
            fail("Unfinished daily letter must reject Tera Ulang")
        } catch (_: IllegalStateException) {}

        nextRoll = 5
        val reroll = dailyRepo.teraUlang(date, 0)
        assertEquals(TeraUlangResult(5, "Rapi", "Sayap"), reroll)
        assertTrue(reroll.upgraded)
        assertEquals("Sayap", db.game().cardByPlace(slot0.placeId)!!.stampVariant)
        assertEquals(5, db.game().encounter(slot0.placeId)!!.roll)

        nextRoll = 1
        assertEquals(reroll, dailyRepo.teraUlang(date, 0))
        assertEquals("Sayap", db.game().cardByPlace(slot0.placeId)!!.stampVariant)
        assertEquals(5, db.game().encounter(slot0.placeId)!!.roll)

        day = day.plusDays(1)
        val nextDay = dailyRepo.ensureDaily()
        assertEquals(3, nextDay.size)
        assertTrue(nextDay.all { it.date == day.toString() })
        assertEquals(6, dailyRepo.daily.first().size)

        dailyRepo.reset()
        assertTrue(dailyRepo.daily.first().isEmpty())
    }

    @Test fun sideLetterFinishesOnlyWithTheRequestedSector() = runBlocking {
        var day = LocalDate.of(2026, 12, 10)
        val dailyRepo = GameRepository(db, content, today = { day }) { 3 }

        capture(tugu, "aksara")
        day = day.plusDays(1)
        val picked = dailyRepo.ensureDaily().firstOrNull { it.placeId == tugu && it.sector != null }
        val target = picked ?: run {
            day = day.plusDays(1)
            val row = DailyLetter(date = day.toString(), slot = 0, placeId = tugu, sector = 4, createdAt = 1L)
            db.game().insertDaily(listOf(row))
            row
        }
        val wantedSector = requireNotNull(target.sector)
        val otherSector = (wantedSector + 1) % ViewSector.COUNT

        val wrong = dailyRepo.addView(tugu, NewView(otherSector, "/wrong.jpg", 2048, 1536))
        assertEquals(0, wrong.finishedDaily)
        assertNull(db.game().dailySlot(target.date, target.slot)!!.completedAt)

        val right = dailyRepo.addView(tugu, NewView(wantedSector, "/right.jpg", 2048, 1536))
        assertEquals(1, right.finishedDaily)
        assertNotNull(db.game().dailySlot(target.date, target.slot)!!.completedAt)
    }
}
