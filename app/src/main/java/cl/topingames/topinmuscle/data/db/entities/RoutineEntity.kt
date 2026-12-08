package cl.topingames.topinmuscle.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.topingames.topinmuscle.domain.model.*

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val exercises: List<RoutineExercise>,   // JSON via Converter
    val estimatedMinutes: Int,
    val targetMuscles: List<MuscleGroup>,   // JSON via Converter
    val equipment: List<Equipment>,         // JSON via Converter
    val spaceRequired: Space,
    val difficulty: DifficultyLevel,
    val goal: WorkoutGoal,
    val isCustom: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUsedAt: Long? = null,
    val usageCount: Int = 0,
) {
    fun toDomain() = Routine(
        id = id,
        name = name,
        description = description,
        exercises = exercises,
        estimatedMinutes = estimatedMinutes,
        targetMuscles = targetMuscles,
        equipment = equipment,
        spaceRequired = spaceRequired,
        difficulty = difficulty,
        goal = goal,
        isCustom = isCustom,
    )
}

fun Routine.toEntity(createdAt: Long = System.currentTimeMillis()) = RoutineEntity(
    id = id,
    name = name,
    description = description,
    exercises = exercises,
    estimatedMinutes = estimatedMinutes,
    targetMuscles = targetMuscles,
    equipment = equipment,
    spaceRequired = spaceRequired,
    difficulty = difficulty,
    goal = goal,
    isCustom = isCustom,
    createdAt = createdAt,
)
