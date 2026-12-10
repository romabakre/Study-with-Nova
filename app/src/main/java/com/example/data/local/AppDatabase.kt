package com.example.data.local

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val studentCode: String,
    val learningTrack: String,
    val xp: Long,
    val epCoins: Long,
    val questsCompleted: Long,
    val flashcardsMastered: Long,
    val avatarSkin: String,
    val avatarHair: String,
    val avatarOutfit: String,
    val avatarAccessory: String,
    val avatarAccent: String,
    val avatarExpression: String,
    val ownedItemsCsv: String
)

@Entity(tableName = "podcast_episodes")
data class PodcastEpisodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val sourceLabel: String,
    val teacherIntro: String,
    val segmentsJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val episodeId: Long = 0L,
    val subject: String,
    val lessonTitle: String,
    val question: String,
    val hint: String,
    val answer: String,
    val thinkingType: String,
    val mastered: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quest_logs")
data class QuestLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val zoneId: String,
    val zoneTitle: String,
    val score: Long,
    val xpEarned: Long,
    val coinsEarned: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface EducationalDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1")
    suspend fun getProfileOnce(): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    @Query("SELECT * FROM podcast_episodes ORDER BY createdAtMillis DESC")
    fun observeEpisodes(): Flow<List<PodcastEpisodeEntity>>

    @Query("SELECT COUNT(*) FROM podcast_episodes")
    suspend fun countEpisodes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: PodcastEpisodeEntity): Long

    @Query("DELETE FROM podcast_episodes WHERE id = :episodeId")
    suspend fun deleteEpisode(episodeId: Long)

    @Query("SELECT * FROM flashcards ORDER BY mastered ASC, createdAtMillis DESC")
    fun observeFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun countFlashcards(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(cards: List<FlashcardEntity>)

    @Query("UPDATE flashcards SET mastered = :mastered WHERE id = :cardId")
    suspend fun setFlashcardMastered(cardId: Long, mastered: Boolean)

    @Query("DELETE FROM flashcards WHERE id = :cardId")
    suspend fun deleteFlashcard(cardId: Long)

    @Query("SELECT * FROM quest_logs ORDER BY createdAtMillis DESC LIMIT 20")
    fun observeQuestLogs(): Flow<List<QuestLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestLog(log: QuestLogEntity)
}

@Database(
    entities = [
        StudentProfileEntity::class,
        PodcastEpisodeEntity::class,
        FlashcardEntity::class,
        QuestLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun educationalDao(): EducationalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "educational_place_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
