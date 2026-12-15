package cl.topingames.topinmuscle.data.repository

import cl.topingames.topinmuscle.data.db.dao.WorkoutSessionDao
import cl.topingames.topinmuscle.data.db.entities.toEntity
import cl.topingames.topinmuscle.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutSessionRepository @Inject constructor(
    private val sessionDao: WorkoutSessionDao,
) {
    fun getAllSessions(): Flow<List<WorkoutSession>> =
        sessionDao.getAllSessions().map { list -> list.map { it.toDomain() } }

    fun getRecentSessions(limit: Int = 10): Flow<List<WorkoutSession>> =
        sessionDao.getRecentSessions(limit).map { list -> list.map { it.toDomain() } }

    suspend fun saveSession(session: WorkoutSession) =
        sessionDao.insertSession(session.toEntity())

    suspend fun deleteSession(id: String) = sessionDao.deleteById(id)

    fun getTotalWorkouts(): Flow<Int> = sessionDao.getTotalWorkouts()
    fun getTotalVolume(): Flow<Float?> = sessionDao.getTotalVolume()
    fun getTotalMinutes(): Flow<Int?> = sessionDao.getTotalMinutes()

    /** Racha actual: días seguidos con entreno. Sigue viva si el último fue hoy o ayer. */
    suspend fun getCurrentStreak(): Int {
        val days = sessionDao.getActiveDays()
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()
        var day = LocalDate.now()
        if (day !in days) day = day.minusDays(1)
        var streak = 0
        while (day in days) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    suspend fun getWeeklyVolume(): List<Pair<String, Float>> {
        val since = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        return sessionDao.getWeeklyVolume(since).map { it.day to it.volume }
    }
}
