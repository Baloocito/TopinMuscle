package cl.topingames.topinmuscle.data.repository

import cl.topingames.topinmuscle.data.db.dao.RoutineDao
import cl.topingames.topinmuscle.data.db.entities.toEntity
import cl.topingames.topinmuscle.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil
import kotlin.math.roundToInt

@Singleton
class RoutineRepository @Inject constructor(
    private val routineDao: RoutineDao,
    private val exerciseRepo: ExerciseRepository,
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

    private data class Planned(
        val exercise: Exercise,
        val sets: Int,
        val amount: Int,      // reps, o segundos si el ejercicio es por tiempo
        val restSeconds: Int,
        val totalSeconds: Int,
    )

    /**
     * Árbol de decisión offline: espacio + equipamiento + objetivo + duración (+ músculos).
     * Reglas del catálogo: un ejercicio es elegible si TODO su equipamiento (salvo "solo cuerpo")
     * está disponible y su espacio requerido es <= al espacio elegido.
     * Devuelve null si no hay ningún ejercicio posible con esa combinación.
     */
    fun generateRoutine(
        availableEquipment: List<Equipment>,
        space: Space,
        goal: WorkoutGoal,
        targetMinutes: Int,
        targetMuscles: List<MuscleGroup> = emptyList(),
    ): Routine? {
        val eligible = exerciseRepo.all.filter { ex ->
            ex.spaceRequired.ordinal <= space.ordinal &&
                ex.equipment.all { it == Equipment.NONE || it in availableEquipment }
        }
        val pool = if (targetMuscles.isEmpty()) eligible
        else eligible.filter { ex -> ex.primaryMuscles.any { it in targetMuscles } }
        if (pool.isEmpty()) return null

        val focus: Set<MuscleGroup> =
            if (targetMuscles.isEmpty()) MuscleGroup.entries.toSet() else targetMuscles.toSet()
        val budgetSeconds = targetMinutes * 60
        val covered = mutableSetOf<MuscleGroup>()
        val remaining = pool.shuffled().toMutableList()
        val picked = mutableListOf<Planned>()
        var used = 0

        while (remaining.isNotEmpty() && picked.size < MAX_EXERCISES && used < budgetSeconds) {
            // Prioriza músculos aún sin trabajar y, a igualdad, los ejercicios compuestos.
            val next = remaining.maxWithOrNull(
                compareBy<Exercise>(
                    { ex -> ex.primaryMuscles.count { it in focus && it !in covered } },
                    { ex -> if (ex.isCompound) 1 else 0 },
                )
            ) ?: break
            remaining.remove(next)
            val plan = plan(next, goal)
            if (picked.size >= MIN_EXERCISES && used + plan.totalSeconds > budgetSeconds * 1.15) continue
            picked += plan
            used += plan.totalSeconds
            covered += next.primaryMuscles
        }

        // Compuestos primero, que es cuando hay más energía.
        val ordered = picked.sortedByDescending { it.exercise.isCompound }
        val exercises = ordered.mapIndexed { idx, p ->
            RoutineExercise(
                exerciseId = p.exercise.id,
                sets = p.sets,
                reps = p.amount,
                restSeconds = p.restSeconds,
                order = idx,
            )
        }

        return Routine(
            id = UUID.randomUUID().toString(),
            name = buildRoutineName(goal, space, targetMuscles),
            description = "Rutina para ${goalLabel(goal).lowercase()} · ${targetMinutes} min",
            exercises = exercises,
            estimatedMinutes = ceil(used / 60.0).toInt().coerceAtLeast(1),
            targetMuscles = ordered.flatMap { it.exercise.primaryMuscles }.distinct(),
            equipment = ordered.flatMap { it.exercise.equipment }.distinct(),
            spaceRequired = space,
            difficulty = ordered.maxOf { it.exercise.difficulty },
            goal = goal,
            isCustom = false,
        )
    }

    /** Ajusta series, repeticiones/segundos y descanso del catálogo según el objetivo. */
    private fun plan(ex: Exercise, goal: WorkoutGoal): Planned {
        val sets = when (goal) {
            WorkoutGoal.STRENGTH -> ex.defaultSets + 1
            WorkoutGoal.MOBILITY -> (ex.defaultSets - 1).coerceAtLeast(2)
            else -> ex.defaultSets
        }
        val restFactor = when (goal) {
            WorkoutGoal.STRENGTH -> 1.5f
            WorkoutGoal.ENDURANCE, WorkoutGoal.MOBILITY -> 0.7f
            else -> 1f
        }
        val rest = (ex.defaultRestSeconds * restFactor).roundToInt().coerceAtLeast(15)
        val amountFactor = if (ex.isTimed) {
            if (goal == WorkoutGoal.ENDURANCE) 1.3f else 1f
        } else when (goal) {
            WorkoutGoal.STRENGTH -> 0.7f
            WorkoutGoal.ENDURANCE -> 1.5f
            else -> 1f
        }
        val amount = (ex.defaultReps * amountFactor).roundToInt()
            .coerceAtLeast(if (ex.isTimed) 10 else 3)
        val setSeconds = (ex.setDurationSeconds * amount / ex.defaultReps.coerceAtLeast(1).toFloat()).roundToInt()
        return Planned(ex, sets, amount, rest, sets * (setSeconds + rest))
    }

    private fun goalLabel(goal: WorkoutGoal) = when (goal) {
        WorkoutGoal.STRENGTH -> "Fuerza"
        WorkoutGoal.HYPERTROPHY -> "Hipertrofia"
        WorkoutGoal.ENDURANCE -> "Resistencia"
        WorkoutGoal.MOBILITY -> "Movilidad"
    }

    private fun buildRoutineName(goal: WorkoutGoal, space: Space, muscles: List<MuscleGroup>): String {
        val goalName = goalLabel(goal)
        return if (muscles.isNotEmpty()) {
            "$goalName · ${muscles.take(2).joinToString(" & ") { it.displayName }}"
        } else {
            "$goalName · Cuerpo completo"
        }
    }

    private companion object {
        const val MIN_EXERCISES = 3
        const val MAX_EXERCISES = 10
    }
}
