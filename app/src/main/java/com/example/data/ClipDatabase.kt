package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_account")
data class UserAccount(
    @PrimaryKey val id: String = "user_default",
    val email: String = "creator@clipai.io",
    val name: String = "Viral Creator",
    val isLoggedIn: Boolean = false,
    val subscriptionTier: String = "free", // "free", "creator_pro", "studio_max"
    val creditsRemaining: Int = 30, // minutes of video processing left
    val registeredDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "processed_videos")
data class ProcessedVideo(
    @PrimaryKey val id: String,
    val title: String,
    val sourceUrl: String,
    val videoType: String, // "UPLOAD" or "YOUTUBE"
    val durationSeconds: Int,
    val status: String, // "QUEUED", "TRANSCRIBING", "ANALYZING_AI", "CLIPPING", "COMPLETED", "FAILED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "viral_clips")
data class ViralClip(
    @PrimaryKey val id: String,
    val videoId: String,
    val title: String,
    val description: String,
    val hashtags: String,
    val startTimeSeconds: Int,
    val endTimeSeconds: Int,
    val viralityScore: Int, // 1 to 100
    val viralityReason: String,
    val subtitlesJson: String, // Serialized word-level timing subtitles
    val subtitleStyle: String = "HORMOZI", // "HORMOZI", "MRBEAST", "MINIMAL"
    val language: String = "English",
    val isDownloaded: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface ClipDao {
    @Query("SELECT * FROM user_account WHERE id = 'user_default' LIMIT 1")
    fun getUserAccountFlow(): Flow<UserAccount?>

    @Query("SELECT * FROM user_account WHERE id = 'user_default' LIMIT 1")
    suspend fun getUserAccount(): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: UserAccount)

    @Query("SELECT * FROM processed_videos ORDER BY timestamp DESC")
    fun getProcessedVideosFlow(): Flow<List<ProcessedVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProcessedVideo(video: ProcessedVideo)

    @Query("SELECT * FROM viral_clips WHERE videoId = :videoId ORDER BY viralityScore DESC")
    fun getClipsForVideoFlow(videoId: String): Flow<List<ViralClip>>

    @Query("SELECT * FROM viral_clips ORDER BY timestamp DESC")
    fun getAllClipsFlow(): Flow<List<ViralClip>>

    @Query("SELECT * FROM viral_clips WHERE id = :clipId LIMIT 1")
    suspend fun getClipById(clipId: String): ViralClip?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertViralClip(clip: ViralClip)

    @Update
    suspend fun updateViralClip(clip: ViralClip)

    @Query("DELETE FROM viral_clips WHERE id = :clipId")
    suspend fun deleteClip(clipId: String)

    @Query("DELETE FROM processed_videos WHERE id = :videoId")
    suspend fun deleteVideo(videoId: String)

    @Query("DELETE FROM viral_clips WHERE videoId = :videoId")
    suspend fun deleteClipsForVideo(videoId: String)
}

@Database(
    entities = [UserAccount::class, ProcessedVideo::class, ViralClip::class],
    version = 1,
    exportSchema = false
)
abstract class ClipDatabase : RoomDatabase() {
    abstract fun clipDao(): ClipDao

    companion object {
        @Volatile
        private var INSTANCE: ClipDatabase? = null

        fun getDatabase(context: android.content.Context): ClipDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClipDatabase::class.java,
                    "clip_ai_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
