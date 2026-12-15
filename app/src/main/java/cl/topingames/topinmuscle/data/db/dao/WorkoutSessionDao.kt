package cl.topingames.topinmuscle.data.db.dao

import androidx.room.*
import cl.topingames.topinmuscle.data.db.entities.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMs DESC")
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMs DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 10): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE routineId = :routineId ORDER BY startTimeMs DESC")
    fun getSessionsByRoutine(routineId: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :id")
    suspend fun getSessionById(id: String): WorkoutSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    // Streak: days with at least 1 session in last N days
    @Query("""
        SELECT COUNT(DISTINCT date(startTimeMs / 1000, 'unixepoch', 'localtime'))
        FROM workout_sessions
        WHERE startTimeMs >= :sinceMs
    """)
    suspend fun countActiveDays(sinceMs: Long): Int

    // Días (hora local) en que hubo al menos un entreno, del más reciente al más antiguo
    @Query("SELECT DISTINCT date(startTimeMs / 1000, 'unixepoch', 'localtime') FROM workout_sessions ORDER BY 1 DESC")
    suspend fun getActiveDays(): List<String>

    // Stats
    @Query("SELECT COUNT(*) FROM workout_sessions")
    fun getTotalWorkouts(): Flow<Int>

    @Query("SELECT SUM(totalVolume) FROM workout_sessions")
    fun getTotalVolume(): Flow<Float?>

    @Query("SELECT SUM(durationMinutes) FROM workout_sessions")
    fun getTotalMinutes(): Flow<Int?>

    // Last 7 days volume per day (for mini chart)
    @Query("""
        SELECT date(startTimeMs / 1000, 'unixepoch', 'localtime') as day,
               SUM(totalVolume) as volume
        FROM workout_sessions
        WHERE startTimeMs >= :sinceMs
        GROUP BY day
        ORDER BY day ASC
    """)
    suspend fun getWeeklyVolume(sinceMs: Long): List<DayVolume>
}

data class DayVolume(val day: String, val volume: Float)
