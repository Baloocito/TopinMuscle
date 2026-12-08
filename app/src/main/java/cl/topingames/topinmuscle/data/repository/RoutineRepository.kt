package cl.topingames.topinmuscle.data.repository

import cl.topingames.topinmuscle.data.db.ExerciseData
import cl.topingames.topinmuscle.data.db.dao.RoutineDao
import cl.topingames.topinmuscle.data.db.entities.toEntity
import cl.topingames.topinmuscle.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineRepository @Inject constructor(
    private val routineDao: RoutineDao,
) {
    fun getAllRoutines(): Flow<List<Routine>> =
        routineDao.getAllRoutines().map { list -> list.map { it.toDomain() } }

    fun getCustomRoutines(): Flow<List<Routine>> =
        routineDao.getCustomRoutines().map { list -> list.map { it.toDomain() } }

    suspend fun getRoutineById(id: String): Routine? =
        routineDao.getRoutineById(id)?.toDomain()

    suspend fun saveRoutine(routine: Routine) =
        routineDao.upsertRoutine(routine.toEntity())

    suspend fun deleteRoutine(routine: Routine) =
        routineDao.deleteRoutine(routine.toEntity())

    suspend fun markAsUsed(routineId: String) =
        routineDao.markAsUsed(routineId)

    /**
     * Árbol de decisión offline.
     * Genera rutinas precargadas según espacio + equipamiento + objetivo + duración.
     */
    suspend fun generateRoutine(
        availableEquipment: List<Equipment>,
        space: Space,
        goal: WorkoutGoal,
        targetMinutes: Int,
        targetMuscles: List<MuscleGroup> = emptyList(),
    ): Routine {
        val setsPerExercise = when (goal) {
            WorkoutGoal.STRENGTH -> 5
            WorkoutGoal.HYPERTROPHY -> 4
            WorkoutGoal.ENDURANCE -> 3
            WorkoutGoal.MOBILITY -> 2
        }
        val repsPerSet = when (goal) {
            WorkoutGoal.STRENGTH -> 5
            WorkoutGoal.HYPERTROPHY -> 10
            WorkoutGoal.ENDURANCE -> 20
            WorkoutGoal.MOBILITY -> 15
        }
        val restSeconds = when (goal) {
            WorkoutGoal.STRENGTH -> 180
            WorkoutGoal.HYPERTROPHY -> 90
            WorkoutGoal.ENDURANCE -> 45
            WorkoutGoal.MOBILITY -> 30
        }

        // Tiempo por ejercicio: sets × (reps × 3seg) + sets × rest
        val timePerExercise = setsPerExercise * (repsPerSet * 3 + restSeconds)
        val maxExercises = (targetMinutes * 60 / timePerExercise).coerceIn(3, 8)

        // Filtrar ejercicios por espacio y equipamiento disponible
        val allEquipment = availableEquipment + Equipment.NONE
        val eligible = ExerciseData.all.filter { ex ->
            ex.spaceRequired <= space && ex.equipment.any { it in allEquipment }
        }

        // Si hay músculos objetivo, priorizar esos
        val selected = if (targetMuscles.isNotEmpty()) {
            val targeted = eligible.filter { ex ->
                ex.muscleGroups.any { it in targetMuscles }
            }.take(maxExercises)
            if (targeted.size < maxExercises) {
                targeted + eligible.filter { it !in targeted }.take(maxExercises - targeted.size)
            } else targeted
        } else {
            eligible.shuffled().take(maxExercises)
        }

        val exercises = selected.mapIndexed { idx, ex ->
            RoutineExercise(
                exerciseId = ex.id,
                sets = setsPerExercise,
                reps = repsPerSet,
                restSeconds = restSeconds,
                order = idx,
            )
        }

        val estimatedTime = selected.size * setsPerExercise * (repsPerSet * 3 + restSeconds) / 60

        return Routine(
            id = UUID.randomUUID().toString(),
            name = buildRoutineName(goal, space, targetMuscles),
            description = "Rutina generada para ${goal.name.lowercase()} · ${space.name.lowercase()} · ${targetMinutes}min",
            exercises = exercises,
            estimatedMinutes = estimatedTime,
            targetMuscles = selected.flatMap { it.muscleGroups }.distinct(),
            equipment = selected.flatMap { it.equipment }.distinct(),
            spaceRequired = space,
            difficulty = DifficultyLevel.INTERMEDIATE,
            goal = goal,
            isCustom = false,
        )
    }

    private fun buildRoutineName(
        goal: WorkoutGoal,
        space: Space,
        muscles: List<MuscleGroup>,
    ): String {
        val goalName = when (goal) {
            WorkoutGoal.STRENGTH -> "Fuerza"
            WorkoutGoal.HYPERTROPHY -> "Hipertrofia"
            WorkoutGoal.ENDURANCE -> "Resistencia"
            WorkoutGoal.MOBILITY -> "Movilidad"
        }
        return if (muscles.isNotEmpty()) {
            "$goalName · ${muscles.take(2).joinToString(" & ") { it.displayName }}"
        } else {
            "$goalName · ${space.name.lowercase().replaceFirstChar { it.uppercase() }}"
        }
    }
}

// Comparable extension para Space (smaller space = smaller index)
operator fun Space.compareTo(other: Space) = ordinal.compareTo(other.ordinal)
