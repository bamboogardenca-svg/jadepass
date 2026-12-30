package app.jadepass.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/**
 * Strictly isolated READ-WRITE user database (user_data.db).
 * Never stores CC-CEDICT/CC-Canto rows — prevents ShareAlike contamination
 * and protects the 25 MB Auto Backup quota.
 */
@Entity(tableName = "fsrs_cards")
data class FsrsCardEntity(
    @PrimaryKey val cardKey: String,
    val entryUid: String,
    val trackId: String,
    val stability: Double,
    val difficulty: Double,
    val elapsedDays: Double,
    val scheduledDays: Long,
    val reps: Int,
    val lapses: Int,
    val phase: String,
    val lastReviewUtcMillis: Long?,
    val dueUtcMillis: Long
)

@Entity(tableName = "review_logs")
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardKey: String,
    val reviewedAtUtcMillis: Long,
    val rating: Int,
    val elapsedMillis: Long,
    val schedulerVersion: String
)

@Entity(tableName = "saved_words")
data class SavedWordEntity(
    @PrimaryKey val entryUid: String,
    val savedAtUtcMillis: Long
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val episodeId: String,
    val completedAtUtcMillis: Long
)

@Dao
interface UserDataDao {
    @Query("SELECT * FROM fsrs_cards WHERE cardKey = :cardKey")
    suspend fun getCard(cardKey: String): FsrsCardEntity?

    @Query("SELECT * FROM fsrs_cards")
    suspend fun getAllCards(): List<FsrsCardEntity>

    @Query("SELECT * FROM fsrs_cards")
    fun observeAllCards(): Flow<List<FsrsCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCard(card: FsrsCardEntity)

    @Query("DELETE FROM fsrs_cards WHERE cardKey = :cardKey")
    suspend fun deleteCard(cardKey: String)

    @Insert
    suspend fun insertReviewLog(log: ReviewLogEntity): Long

    @Query("DELETE FROM review_logs WHERE id = :logId")
    suspend fun deleteReviewLogById(logId: Long)

    @Query("SELECT * FROM review_logs ORDER BY reviewedAtUtcMillis ASC")
    suspend fun getAllReviewLogs(): List<ReviewLogEntity>

    @Query("SELECT * FROM saved_words")
    fun observeSavedWords(): Flow<List<SavedWordEntity>>

    @Query("SELECT * FROM saved_words")
    suspend fun getAllSavedWords(): List<SavedWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWord(entity: SavedWordEntity)

    @Query("DELETE FROM saved_words WHERE entryUid = :entryUid")
    suspend fun removeSavedWord(entryUid: String)

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllLessonProgress(): List<LessonProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markEpisodeDone(entity: LessonProgressEntity)
}

@Database(
    entities = [
        FsrsCardEntity::class,
        ReviewLogEntity::class,
        SavedWordEntity::class,
        LessonProgressEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDataDao(): UserDataDao

    companion object {
        @Volatile
        private var instance: UserDatabase? = null

        fun getInstance(context: Context): UserDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                UserDatabase::class.java,
                "user_data.db"
            )
                // Deterministic SQLite 3.46+ across API 26–36
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
                .also { instance = it }
        }
    }
}
