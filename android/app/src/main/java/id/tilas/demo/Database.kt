package id.tilas.demo

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** One encounter per landmark (v2). */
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
    val resolvedAt: Long? = null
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
    val createdAt: Long
)

/** A saved postcard with its landmark. "Captured" is derived from this join (ADR-0003); there is no status column. */
data class CapturedCard(@Embedded val card: Postcard, val placeId: String, val roll: Int?)

@Dao
interface GameDao {
    @Query("SELECT * FROM encounters WHERE mode = 'demo'") fun observeEncounters(): Flow<List<Encounter>>
    @Query("SELECT * FROM encounters WHERE mode = 'demo' AND placeId = :placeId") suspend fun encounter(placeId: String): Encounter?
    @Query("SELECT cards.*, encounters.placeId AS placeId, encounters.roll AS roll FROM cards JOIN encounters ON cards.encounterId = encounters.id WHERE cards.mode = 'demo' ORDER BY cards.createdAt")
    fun observeCaptured(): Flow<List<CapturedCard>>
    @Query("SELECT * FROM cards WHERE encounterId = :id") suspend fun card(id: String): Postcard?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(encounter: Encounter): Long
    @Update suspend fun update(encounter: Encounter)
    @Insert suspend fun insert(card: Postcard)
}

@Database(entities = [Encounter::class, Postcard::class], version = 2, exportSchema = true)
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
        fun open(context: Context, name: String = DEMO_NAME): TilasDatabase =
            Room.databaseBuilder(context.applicationContext, TilasDatabase::class.java, name).addMigrations(MIGRATION_1_2).build()
    }
}
