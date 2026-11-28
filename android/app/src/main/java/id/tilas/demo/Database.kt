package id.tilas.demo

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "encounters", indices = [Index(value = ["mode", "chapterId"], unique = true)])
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

@Entity(tableName = "cards", indices = [Index(value = ["encounterId"], unique = true), Index(value = ["mode", "chapterId", "path"], unique = true)],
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

@Dao
interface GameDao {
    @Query("SELECT * FROM encounters WHERE mode = 'demo' LIMIT 1") fun observeEncounter(): Flow<Encounter?>
    @Query("SELECT * FROM encounters WHERE mode = 'demo' LIMIT 1") suspend fun encounter(): Encounter?
    @Query("SELECT * FROM cards WHERE mode = 'demo' ORDER BY createdAt") fun observeCards(): Flow<List<Postcard>>
    @Query("SELECT * FROM cards WHERE encounterId = :id") suspend fun card(id: String): Postcard?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(encounter: Encounter): Long
    @Update suspend fun update(encounter: Encounter)
    @Insert suspend fun insert(card: Postcard)
}

@Database(entities = [Encounter::class, Postcard::class], version = 1, exportSchema = true)
abstract class TilasDatabase : RoomDatabase() {
    abstract fun game(): GameDao
    companion object {
        const val DEMO_NAME = "tilas-demo.db"
        fun open(context: Context, name: String = DEMO_NAME): TilasDatabase =
            Room.databaseBuilder(context.applicationContext, TilasDatabase::class.java, name).build()
    }
}
