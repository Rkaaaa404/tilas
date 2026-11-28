package id.tilas.demo

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "test-persistence.db"
    private lateinit var db: TilasDatabase
    private lateinit var repo: GameRepository
    private var calls = 0
    private fun reopen() {
        db = TilasDatabase.open(context, name)
        repo = GameRepository(db, DemoContent.load(context)) { calls++; 6 }
    }
    @Before fun setup() { context.deleteDatabase(name); calls = 0; reopen() }
    @After fun cleanup() { db.close(); context.deleteDatabase(name) }
    private suspend fun arriveAndOpen() {
        repo.arrive(ArrivalStatus(unlocked = true))
        repo.openLetter()
    }
    @Test fun phasesAndCardSurviveDatabaseReopen() = runBlocking {
        repo.start(); repo.start()
        val id = db.game().encounter()!!.id
        db.close(); reopen()
        assertEquals(Phase.MAP.name, db.game().encounter()!!.phase)
        arriveAndOpen(); repo.choose("aksara"); repo.choose("pilar")
        db.close(); reopen()
        assertEquals("pilar", db.game().encounter()!!.path)
        repo.useSketch()
        coroutineScope { (1..10).map { async { repo.roll() } }.awaitAll().forEach { assertEquals(6, it) } }
        assertEquals(1, calls)
        db.close(); reopen()
        assertEquals(6, repo.roll())
        assertEquals(1, calls)
        val card = repo.resolve()
        coroutineScope { (1..10).map { async { repo.resolve() } }.awaitAll().forEach { assertEquals(card, it) } }
        db.close(); reopen()
        assertEquals(listOf(card), repo.cards.first())
        assertEquals(id, db.game().encounter()!!.id)
        assertEquals(Phase.CARD.name, db.game().encounter()!!.phase)
        assertNotNull(db.game().encounter()!!.resolvedAt)
        assertEquals("Sayap", card.stampVariant)
        assertEquals("sketch", card.evidenceKind)
    }
    @Test fun cannotResolveBeforeEvidenceAndRoll() = runBlocking {
        repo.start()
        try { repo.resolve(); fail("Resolve must reject MAP") } catch (_: IllegalStateException) { }
        assertTrue(repo.cards.first().isEmpty())
        arriveAndOpen(); repo.choose("aksara"); repo.useSketch()
        try { repo.resolve(); fail("Resolve must reject missing roll") } catch (_: IllegalStateException) { }
        assertTrue(repo.cards.first().isEmpty())
    }
    @Test fun separateDatabaseHasNoDemoProgress() = runBlocking {
        repo.start(); arriveAndOpen(); repo.choose("aksara"); repo.useSketch(); repo.roll(); repo.resolve()
        val isolated = TilasDatabase.open(context, "test-live-empty.db")
        try { assertNull(isolated.game().encounter()); assertTrue(isolated.game().observeCards().first().isEmpty()) }
        finally { isolated.close(); context.deleteDatabase("test-live-empty.db") }
    }
    @Test fun bothPathsProduceDistinctObservations() = runBlocking {
        repo.start(); arriveAndOpen(); repo.choose("aksara"); repo.useSketch(); repo.roll()
        val aksara = repo.resolve()
        assertEquals("aksara", aksara.path)
        assertTrue(aksara.observation.contains("SURABAYA"))
        assertNotEquals(DemoContent.load(context).prompt("pilar").observation, aksara.observation)
    }
    @Test fun failedCompletionRollsBackCardInsert() = runBlocking {
        repo.start(); arriveAndOpen(); repo.choose("aksara"); repo.useSketch(); repo.roll()
        db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_resolution BEFORE UPDATE ON encounters WHEN NEW.phase = 'CARD' BEGIN SELECT RAISE(ABORT, 'simulated disk failure'); END")
        var failed = false
        try { repo.resolve() } catch (_: android.database.sqlite.SQLiteException) { failed = true }
        assertTrue(failed)
        assertTrue(repo.cards.first().isEmpty())
        assertEquals(Phase.STAMP.name, db.game().encounter()!!.phase)
        db.openHelper.writableDatabase.execSQL("DROP TRIGGER fail_resolution")
        repo.resolve()
        assertEquals(1, repo.cards.first().size)
    }
    @Test fun arrivalPersistsAcrossRestartAndCannotBeSkipped() = runBlocking {
        repo.start()
        try { repo.openLetter(); fail("Arrival must be validated") } catch (_: IllegalStateException) { }
        try { repo.arrive(ArrivalStatus(count = 1)); fail("One fix is insufficient") } catch (_: IllegalStateException) { }
        repo.arrive(ArrivalStatus(count = 2, unlocked = true))
        db.close(); reopen()
        assertEquals(Phase.ARRIVED.name, db.game().encounter()!!.phase)
        repo.openLetter()
        assertEquals(Phase.ENVELOPE.name, db.game().encounter()!!.phase)
    }
}
