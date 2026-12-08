package cl.topingames.topinmuscle.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.topingames.topinmuscle.domain.model.CompletedExercise
import cl.topingames.topinmuscle.domain.model.WorkoutSession

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val routineName: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationMinutes: Int,
    val exercises: List<CompletedExercise>,  // JSON via Converter
    val totalVolume: Float,
    val totalSets: Int,
    val notes: String,
) {
    fun toDomain() = WorkoutSession(
        id = id,
        routineId = routineId,
        routineName = routineName,
        startTimeMs = startTimeMs,
        endTimeMs = endTimeMs,
        durationMinutes = durationMinutes,
        exercises = exercises,
        totalVolume = totalVolume,
        totalSets = totalSets,
        notes = notes,
    )
}

fun WorkoutSession.toEntity() = WorkoutSessionEntity(
    id = id,
    routineId = routineId,
    routineName = routineName,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs,
    durationMinutes = durationMinutes,
    exercises = exercises,
    totalVolume = totalVolume,
    totalSets = totalSets,
    notes = notes,
)
