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

    @Test fun v2CardKeepsItsDataAndGainsCameraAndArchiveColumns() {
        helper.createDatabase("migration-test-3", 2).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',4,'local',1)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Rapi','sketch','obs',1)")
        }
        helper.runMigrationsAndValidate("migration-test-3", 3, true, TilasDatabase.MIGRATION_2_3).use { db ->
            db.query("SELECT roll, baseRoll, diceBonus, qualityTier, photoPath FROM encounters").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(4, c.getInt(0)); assertEquals(4, c.getInt(1)); assertEquals(0, c.getInt(2)); assertEquals("sketch", c.getString(3)); assertTrue(c.isNull(4))
            }
            db.query("SELECT stampVariant, archiveState, imagePath, archiveId FROM cards").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("Rapi", c.getString(0)); assertEquals("NONE", c.getString(1)); assertTrue(c.isNull(2)); assertTrue(c.isNull(3))
            }
        }
    }

    @Test fun v3CardKeepsEverythingAndStartsWithoutANote() {
        helper.createDatabase("migration-test-4", 3).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt, diceBonus) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',6,'local',1,0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1,'NONE')")
        }
        helper.runMigrationsAndValidate("migration-test-4", 4, true, TilasDatabase.MIGRATION_3_4).use { db ->
            db.query("SELECT stampVariant, observation, note FROM cards").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("Sayap", c.getString(0)); assertEquals("obs", c.getString(1)); assertTrue(c.isNull(2))
            }
        }
    }

    @Test fun v4EncounterKeepsEverythingAndStartsWithoutAnEvidenceLocation() {
        helper.createDatabase("migration-test-5", 4).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt, diceBonus) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',6,'local',1,0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState, note) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1,'NONE','catatan')")
        }
        helper.runMigrationsAndValidate("migration-test-5", 5, true, TilasDatabase.MIGRATION_4_5).use { db ->
            db.query("SELECT phase, roll, evidenceLat, evidenceLon, evidenceAccuracyM FROM encounters").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("CARD", c.getString(0)); assertEquals(6, c.getInt(1))
                assertTrue(c.isNull(2)); assertTrue(c.isNull(3)); assertTrue(c.isNull(4))
            }
            db.query("SELECT note FROM cards").use { c -> assertTrue(c.moveToFirst()); assertEquals("catatan", c.getString(0)) }
        }
    }

    @Test fun v5CardBecomesFogClearedAndNewCardsStartFogged() {
        helper.createDatabase("migration-test-6", 5).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt, diceBonus, evidenceLat, evidenceLon, evidenceAccuracyM) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',6,'local',1,0,-7.245,112.737,8.0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState, note) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1,'NONE','catatan')")
        }
        helper.runMigrationsAndValidate("migration-test-6", 6, true, TilasDatabase.MIGRATION_5_6).use { db ->
            db.query("SELECT fogCleared FROM cards WHERE id = 'e1'").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(1, c.getInt(0))
            }
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, diceBonus) VALUES ('e2','demo','kantor-gubernur','suara-tertinggal','CARD',0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState) VALUES ('e2','e2','demo','suara-tertinggal','pilar','Rapi','sketch','obs',2,'NONE')")
            db.query("SELECT fogCleared FROM cards WHERE id = 'e2'").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(0, c.getInt(0))
            }
        }
    }

    @Test fun v6CardKeepsEverythingAndViewsTableStartsEmpty() {
        helper.createDatabase("migration-test-7", 6).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt, diceBonus, evidenceLat, evidenceLon, evidenceAccuracyM) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',6,'local',1,0,-7.245,112.737,8.0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState, note, fogCleared) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1,'NONE','catatan',1)")
        }
        helper.runMigrationsAndValidate("migration-test-7", 7, true, TilasDatabase.MIGRATION_6_7).use { db ->
            db.query("SELECT stampVariant, fogCleared FROM cards WHERE id = 'e1'").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("Sayap", c.getString(0)); assertEquals(1, c.getInt(1))
            }
            db.query("SELECT COUNT(*) FROM views").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(0, c.getInt(0))
            }
            db.execSQL("INSERT INTO views (id, mode, placeId, sector, photoPath, headingSource, imageW, imageH, takenAt) VALUES ('v1','demo','tugu-pahlawan',0,'/x.jpg','none',2048,1536,100)")
            db.query("SELECT COUNT(*) FROM views").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(1, c.getInt(0))
            }
        }
    }

    @Test fun v7KeepsEverythingAndDailyTableStartsEmpty() {
        helper.createDatabase("migration-test-8", 7).use { db ->
            db.execSQL("INSERT INTO encounters (id, mode, placeId, chapterId, phase, path, evidenceKind, roll, rollOrigin, resolvedAt, diceBonus, evidenceLat, evidenceLon, evidenceAccuracyM) VALUES ('e1','demo','tugu-pahlawan','suara-tertinggal','CARD','pilar','sketch',6,'local',1,0,-7.245,112.737,8.0)")
            db.execSQL("INSERT INTO cards (id, encounterId, mode, chapterId, path, stampVariant, evidenceKind, observation, createdAt, archiveState, note, fogCleared) VALUES ('e1','e1','demo','suara-tertinggal','pilar','Sayap','sketch','obs',1,'NONE','catatan',1)")
            db.execSQL("INSERT INTO views (id, mode, placeId, sector, photoPath, headingSource, imageW, imageH, takenAt) VALUES ('v1','demo','tugu-pahlawan',0,'/x.jpg','none',2048,1536,100)")
        }
        helper.runMigrationsAndValidate("migration-test-8", 8, true, TilasDatabase.MIGRATION_7_8).use { db ->
            db.query("SELECT stampVariant, fogCleared FROM cards WHERE id = 'e1'").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("Sayap", c.getString(0)); assertEquals(1, c.getInt(1))
            }
            db.query("SELECT placeId, sector FROM views WHERE id = 'v1'").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("tugu-pahlawan", c.getString(0)); assertEquals(0, c.getInt(1))
            }
            db.query("SELECT COUNT(*) FROM daily_letters").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(0, c.getInt(0))
            }
            db.execSQL("INSERT INTO daily_letters (mode, date, slot, placeId, createdAt) VALUES ('demo','2026-12-10',0,'tugu-pahlawan',200)")
            db.query("SELECT COUNT(*) FROM daily_letters").use { c ->
                assertTrue(c.moveToFirst()); assertEquals(1, c.getInt(0))
            }
        }
    }
}
