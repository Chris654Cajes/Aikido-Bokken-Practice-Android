package com.aikido.bokken.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "practice_sessions")
data class PracticeSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val techniqueName: String,
    val techniqueCategory: String,
    val isCorrect: Boolean,
    val confidenceScore: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val durationMillis: Long = 0
)

@Entity(tableName = "technique_stats")
data class TechniqueStats(
    @PrimaryKey val techniqueName: String,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
    val lastPracticed: Long = 0,
    val bestStreak: Int = 0,
    val currentStreak: Int = 0
)

data class TechniqueBreakdown(
    val techniqueName: String,
    val totalAttempts: Int,
    val correctCount: Int
)

@Dao
interface PracticeSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSession): Long

    @Query("SELECT * FROM practice_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<PracticeSession>>

    @Query("SELECT * FROM practice_sessions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 50): Flow<List<PracticeSession>>

    @Query("SELECT COUNT(*) FROM practice_sessions WHERE isCorrect = 1")
    fun getTotalCorrectCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM practice_sessions")
    fun getTotalSessionCount(): Flow<Int>

    @Query("SELECT techniqueName, COUNT(*) as totalAttempts, SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) as correctCount FROM practice_sessions GROUP BY techniqueName")
    fun getTechniqueBreakdown(): Flow<List<TechniqueBreakdown>>
}

@Dao
interface TechniqueStatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: TechniqueStats)

    @Query("SELECT * FROM technique_stats WHERE techniqueName = :name")
    suspend fun getStatsForTechnique(name: String): TechniqueStats?
}

@Database(entities = [PracticeSession::class, TechniqueStats::class], version = 1, exportSchema = false)
abstract class AikidoDatabase : RoomDatabase() {
    abstract fun practiceSessionDao(): PracticeSessionDao
    abstract fun techniqueStatsDao(): TechniqueStatsDao

    companion object {
        @Volatile private var INSTANCE: AikidoDatabase? = null
        fun getDatabase(context: android.content.Context): AikidoDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AikidoDatabase::class.java, "aikido_bokken_db")
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}