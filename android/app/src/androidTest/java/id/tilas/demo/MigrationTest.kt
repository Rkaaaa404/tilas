package id.tilas.demo

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), TilasDatabase::class.java)

    @Test fun v1DemoLetterSurvivesAsTuguPahlawanCapture() {
        helper.createDatabase("migration-test", 1).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt) VALUES ('e1','demo','demo-tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',5,'local',1)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1)")
        }
        helper.runMigrationsAndValidate("migration-test", 2, true, TilasDatabase.MIGRATION_1_2).use { db ->
            db.query("SELECT placeId, phase FROM encounters").use { c -> assertTrue(c.moveToFirst()); assertEquals("tugu-pahlawan", c.getString(0)); assertEquals("CARD", c.getString(1)) }
            db.query("SELECT COUNT(*) FROM cards").use { c -> c.moveToFirst(); assertEquals(1, c.getInt(0)) }
            // v2 allows the same chapter + path at a second landmark.
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase) VALUES ('e2','demo','kantor-gubernur','suara-tertinggal','CARD')")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt) VALUES ('e2','e2','demo','suara-tertinggal','pilar','Rapi','sketch','obs',2)")
        }
    }
}
