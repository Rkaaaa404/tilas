package id.tilas.demo

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** One encounter per landmark (v2+). */
@Entity(tableName = "encounters", indices = [Index(value = ["mode", "placeId"], unique = true)])
data class Encounter(
    @PrimaryKey val id: String,
    val mode: String = "demo",
    val placeId: String,
    val chapterId: String,
    val phase: String = Phase.MAP.name,
    val path: String? = null,
    val evidenceKind: String? = null,
    val roll: Int? = null,
    val rollOrigin: String? = null,
    val resolvedAt: Long? = null,
    /** v3 photo-bonus columns. The bonus was removed on 7 Dec 2026; kept for the schema, no longer written. */
    val qualityTier: String? = null,
    @ColumnInfo(defaultValue = "0") val diceBonus: Int = 0,
    val baseRoll: Int? = null,
    /** v3: re-encoded observation photo (no EXIF) until the card is rendered. */
    val photoPath: String? = null,
    /** v5: where the photo or sketch was taken (ADR-0006); null for older cards and debug teleports without a fix. */
    val evidenceLat: Double? = null,
    val evidenceLon: Double? = null,
    val evidenceAccuracyM: Double? = null
)

@Entity(tableName = "cards", indices = [Index(value = ["encounterId"], unique = true)],
    foreignKeys = [ForeignKey(entity = Encounter::class, parentColumns = ["id"], childColumns = ["encounterId"], onDelete = ForeignKey.RESTRICT)])
data class Postcard(
    @PrimaryKey val id: String,
    val encounterId: String,
    val mode: String,
    val chapterId: String,
    val path: String,
    val stampVariant: String,
    val evidenceKind: String,
    val observation: String,
    val createdAt: Long,
    /** v3: rendered card JPEG (≤50 KB) in filesDir/cards. */
    val imagePath: String? = null,
    @ColumnInfo(defaultValue = "NONE") val archiveState: String = ArchiveState.NONE.name,
    /** v4: the player's own note on the back ([CardNote]); null = none. */
    val note: String? = null,
    val archiveId: String? = null,
    /** v6: the player blew this card's kecamatan fog away (Tiup Halimun). */
    @ColumnInfo(defaultValue = "0") val fogCleared: Boolean = false
)

/** A posed photo of one side of a captured landmark (v7). */
@Entity(tableName = "views", indices = [Index(value = ["mode", "placeId"])])
data class SurveyView(
    @PrimaryKey val id: String,
    val mode: String = "demo",
    val placeId: String,
    val sector: Int,
    val photoPath: String,
    val lat: Double?,
    val lon: Double?,
    val accuracyM: Double?,
    val azimuthDeg: Double?,
    val pitchDeg: Double?,
    val rollDeg: Double?,
    val headingAccuracy: Int?,
    val headingSource: String,
    val focalLengthMm: Double?,
    val sensorWidthMm: Double?,
    val sensorHeightMm: Double?,
    val imageW: Int,
    val imageH: Int,
    val takenAt: Long,
)

/** One Surat Harian slot (v8). */
@Entity(tableName = "daily_letters", primaryKeys = ["mode", "date", "slot"])
data class DailyLetter(
    val mode: String = "demo",
    val date: String,
    val slot: Int,
    val placeId: String,
    val sector: Int?,
    val createdAt: Long,
    val completedAt: Long? = null,
    val rerollRoll: Int? = null,
    val rerollFrom: String? = null,
)

data class PlaceSector(val placeId: String, val sector: Int)

enum class ArchiveState { NONE, PENDING, SHARED, DECLINED }

/** A saved postcard with its landmark. "Captured" is derived from this join (ADR-0003); there is no status column. */
data class CapturedCard(@Embedded val card: Postcard, val placeId: String, val roll: Int?,
    val evidenceLat: Double? = null, val evidenceLon: Double? = null, val evidenceAccuracyM: Double? = null)

@Dao
interface GameDao {
    @Query("SELECT * FROM encounters WHERE mode = 'demo'") fun observeEncounters(): Flow<List<Encounter>>
    @Query("SELECT * FROM encounters WHERE mode = 'demo' AND placeId = :placeId") suspend fun encounter(placeId: String): Encounter?
    @Query("SELECT cards.*, encounters.placeId AS placeId, encounters.roll AS roll, encounters.evidenceLat AS evidenceLat, encounters.evidenceLon AS evidenceLon, encounters.evidenceAccuracyM AS evidenceAccuracyM FROM cards JOIN encounters ON cards.encounterId = encounters.id WHERE cards.mode = 'demo' ORDER BY cards.createdAt")
    fun observeCaptured(): Flow<List<CapturedCard>>
    @Query("SELECT * FROM cards WHERE encounterId = :id") suspend fun card(id: String): Postcard?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(encounter: Encounter): Long
    @Update suspend fun update(encounter: Encounter)
    @Insert suspend fun insert(card: Postcard)
    @Query("UPDATE cards SET imagePath = :path WHERE id = :id") suspend fun setImage(id: String, path: String)
    @Query("UPDATE cards SET note = :note WHERE id = :id") suspend fun setNote(id: String, note: String?)
    @Query("UPDATE cards SET fogCleared = 1 WHERE mode = 'demo' AND encounterId IN (SELECT id FROM encounters WHERE mode = 'demo' AND placeId IN (:placeIds))")
    suspend fun clearFog(placeIds: List<String>)
    @Query("SELECT * FROM views WHERE mode = 'demo' ORDER BY takenAt") fun observeViews(): Flow<List<SurveyView>>
    @Insert suspend fun insert(view: SurveyView)
    @Query("SELECT * FROM daily_letters WHERE mode = 'demo' ORDER BY date, slot") fun observeDaily(): Flow<List<DailyLetter>>
    @Query("SELECT * FROM daily_letters WHERE mode = 'demo' AND date = :date ORDER BY slot") suspend fun daily(date: String): List<DailyLetter>
    @Query("SELECT * FROM daily_letters WHERE mode = 'demo' AND date = :date AND slot = :slot") suspend fun dailySlot(date: String, slot: Int): DailyLetter?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertDaily(rows: List<DailyLetter>)
    @Update suspend fun update(letter: DailyLetter)
    @Query("SELECT encounters.placeId FROM cards JOIN encounters ON cards.encounterId = encounters.id WHERE cards.mode = 'demo'") suspend fun capturedPlaceIds(): List<String>
    @Query("SELECT placeId, sector FROM views WHERE mode = 'demo'") suspend fun viewSectors(): List<PlaceSector>
    @Query("SELECT cards.* FROM cards JOIN encounters ON cards.encounterId = encounters.id WHERE cards.mode = 'demo' AND encounters.placeId = :placeId") suspend fun cardByPlace(placeId: String): Postcard?
    @Query("UPDATE cards SET stampVariant = :variant WHERE id = :id") suspend fun setStamp(id: String, variant: String)
    /** Reset progres: daily letters, views and cards first (cards reference encounters). */
    @Query("DELETE FROM daily_letters WHERE mode = 'demo'") suspend fun clearDaily()
    @Query("DELETE FROM views WHERE mode = 'demo'") suspend fun clearViews()
    @Query("DELETE FROM cards WHERE mode = 'demo'") suspend fun clearCards()
    @Query("DELETE FROM encounters WHERE mode = 'demo'") suspend fun clearEncounters()
}

@Database(entities = [Encounter::class, Postcard::class, SurveyView::class, DailyLetter::class], version = 8, exportSchema = true)
abstract class TilasDatabase : RoomDatabase() {
    abstract fun game(): GameDao
    companion object {
        const val DEMO_NAME = "tilas-demo.db"
        /** v1 keyed one encounter per chapter; v2 keys it per landmark. Rows are kept; the v1 Demo place id is mapped to Tugu Pahlawan. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE encounters SET placeId = 'tugu-pahlawan' WHERE placeId = 'demo-tugu-pahlawan'")
                db.execSQL("DROP INDEX IF EXISTS index_encounters_mode_chapterId")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_encounters_mode_placeId ON encounters (mode, placeId)")
                db.execSQL("DROP INDEX IF EXISTS index_cards_mode_chapterId_path")
            }
        }
        /** v3 adds camera evidence and archive sharing columns; existing rows keep their values. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE encounters ADD COLUMN qualityTier TEXT")
                db.execSQL("ALTER TABLE encounters ADD COLUMN diceBonus INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE encounters ADD COLUMN baseRoll INTEGER")
                db.execSQL("ALTER TABLE encounters ADD COLUMN photoPath TEXT")
                db.execSQL("UPDATE encounters SET qualityTier = 'sketch', baseRoll = roll WHERE evidenceKind = 'sketch'")
                db.execSQL("ALTER TABLE cards ADD COLUMN imagePath TEXT")
                db.execSQL("ALTER TABLE cards ADD COLUMN archiveState TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE cards ADD COLUMN archiveId TEXT")
            }
        }
        /** v4 lets the player write a note on a card; existing cards start without one. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) { db.execSQL("ALTER TABLE cards ADD COLUMN note TEXT") }
        }
        /** v5 records where the evidence was taken (ADR-0006); existing rows stay null. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE encounters ADD COLUMN evidenceLat REAL")
                db.execSQL("ALTER TABLE encounters ADD COLUMN evidenceLon REAL")
                db.execSQL("ALTER TABLE encounters ADD COLUMN evidenceAccuracyM REAL")
            }
        }
        /** v6 tracks Tiup Halimun fog clearing; existing cards count as cleared so old fog never returns. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cards ADD COLUMN fogCleared INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE cards SET fogCleared = 1")
            }
        }
        /** v7 adds Sudut Pandang views; existing cards keep their data and start with no views. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `views` (`id` TEXT NOT NULL, `mode` TEXT NOT NULL, `placeId` TEXT NOT NULL, `sector` INTEGER NOT NULL, `photoPath` TEXT NOT NULL, `lat` REAL, `lon` REAL, `accuracyM` REAL, `azimuthDeg` REAL, `pitchDeg` REAL, `rollDeg` REAL, `headingAccuracy` INTEGER, `headingSource` TEXT NOT NULL, `focalLengthMm` REAL, `sensorWidthMm` REAL, `sensorHeightMm` REAL, `imageW` INTEGER NOT NULL, `imageH` INTEGER NOT NULL, `takenAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_views_mode_placeId` ON `views` (`mode`, `placeId`)")
            }
        }
        /** v8 adds Surat Harian; existing data is untouched. */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `daily_letters` (`mode` TEXT NOT NULL, `date` TEXT NOT NULL, `slot` INTEGER NOT NULL, `placeId` TEXT NOT NULL, `sector` INTEGER, `createdAt` INTEGER NOT NULL, `completedAt` INTEGER, `rerollRoll` INTEGER, `rerollFrom` TEXT, PRIMARY KEY(`mode`, `date`, `slot`))")
            }
        }
        fun open(context: Context, name: String = DEMO_NAME): TilasDatabase =
            Room.databaseBuilder(context.applicationContext, TilasDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8).build()
    }
}
