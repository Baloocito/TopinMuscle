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
import kotlin.random.Random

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

    /** Guarda cambios de una rutina existente conservando su fecha de creación y uso. */
    suspend fun updateRoutine(routine: Routine) {
        val old = routineDao.getRoutineById(routine.id)
        val entity = routine.toEntity(old?.createdAt ?: System.currentTimeMillis())
            .copy(lastUsedAt = old?.lastUsedAt, usageCount = old?.usageCount ?: 0)
        routineDao.upsertRoutine(entity)
    }

    suspend fun deleteRoutine(routine: Routine) =
        routineDao.deleteRoutine(routine.toEntity())

    suspend fun markAsUsed(routineId: String) =
        routineDao.markAsUsed(routineId)

    private data class Planned(
        val exercise: Exercise,
        val anchor: MuscleGroup,   // músculo pedido para el que se eligió
        val sets: Int,
        val amount: Int,           // reps, o segundos si el ejercicio es por tiempo
        val restSeconds: Int,
        val setSeconds: Int,
    ) {
        val totalSeconds get() = sets * (setSeconds + restSeconds)
    }

    /**
     * Árbol de decisión offline: espacio + equipamiento + objetivo + duración + músculos.
     *
     * - Elegible: TODO su equipamiento (salvo "solo cuerpo") disponible y espacio requerido <= elegido.
     * - Reparto: cada músculo pedido recibe al menos un ejercicio propio (primario); luego se
     *   rellena el tiempo dando el siguiente ejercicio al músculo con menos trabajo acumulado.
     * - Si no se piden músculos, arma cuerpo completo con los grupos grandes.
     * - Si no cabe en el tiempo, se reducen las series (mínimo 2) antes de pasarse.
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
        val explicit = targetMuscles.isNotEmpty()
        val targets = if (explicit) targetMuscles.distinct() else FULL_BODY_FOCUS
        val workable = targets.filter { m -> eligible.any { m in it.primaryMuscles } }
        val skipped = targets - workable.toSet()
        if (workable.isEmpty()) return null

        val budget = targetMinutes * 60
        val credit = workable.associateWith { 0.0 }.toMutableMap()   // trabajo acumulado por músculo
        val covered = mutableSetOf<MuscleGroup>()                     // músculos con ejercicio primario propio
        val remaining = eligible.shuffled().toMutableList()
        val picked = mutableListOf<Planned>()

        fun best(m: MuscleGroup): Exercise? = remaining
            .filter { m in it.primaryMuscles }
            .maxByOrNull { ex ->
                ex.primaryMuscles.filter { it in credit }.sumOf { 1.0 / (1.0 + credit.getValue(it)) } +
                    (if (ex.isCompound) 0.5 else 0.0) + Random.nextDouble() * 0.3
            }

        fun register(p: Planned) {
            remaining.remove(p.exercise)
            picked += p
            p.exercise.primaryMuscles.forEach { if (it in credit) { credit[it] = credit.getValue(it) + 1.0; covered += it } }
            p.exercise.secondaryMuscles.forEach { if (it in credit) credit[it] = credit.getValue(it) + 0.5 }
        }

        // Fase 1: cobertura, todos los músculos pedidos tienen al menos un ejercicio propio.
        for (m in workable) {
            if (m in covered || picked.size >= MAX_EXERCISES) continue
            if (!explicit && picked.sumOf { it.totalSeconds } >= budget) break
            val ex = best(m) ?: continue
            register(plan(ex, m, goal))
        }

        // Fase 2: relleno hasta completar el tiempo, parejo entre músculos.
        while (picked.size < MAX_EXERCISES && picked.sumOf { it.totalSeconds } < budget) {
            val m = workable
                .filter { mm -> remaining.any { mm in it.primaryMuscles } }
                .minByOrNull { credit.getValue(it) } ?: break
            val ex = best(m) ?: break
            val p = plan(ex, m, goal)
            if (picked.sumOf { it.totalSeconds } + p.totalSeconds > budget * 1.15) {
                remaining.remove(ex)
                continue
            }
            register(p)
        }

        // Fase 3: ajuste, si se pasó del tiempo, baja series (mínimo 2) empezando por los más largos.
        while (picked.sumOf { it.totalSeconds } > budget * 1.15) {
            val i = picked.indices.filter { picked[it].sets > 2 }
                .maxByOrNull { picked[it].totalSeconds } ?: break
            picked[i] = picked[i].copy(sets = picked[i].sets - 1)
        }

        // Orden: bloque por músculo pedido (en el orden en que se eligieron), compuestos primero.
        val ordered = picked.sortedWith(
            compareBy<Planned>({ workable.indexOf(it.anchor) }, { if (it.exercise.isCompound) 0 else 1 })
        )
        val exercises = ordered.mapIndexed { idx, p ->
            RoutineExercise(
                exerciseId = p.exercise.id,
                sets = p.sets,
                reps = p.amount,
                restSeconds = p.restSeconds,
                order = idx,
            )
        }
        val totalSeconds = ordered.sumOf { it.totalSeconds }

        return Routine(
            id = UUID.randomUUID().toString(),
            name = buildRoutineName(goal, if (explicit) targetMuscles else emptyList()),
            description = if (explicit && skipped.isNotEmpty())
                "Sin ejercicios posibles para: ${skipped.joinToString { it.displayName }} (falta equipo o espacio)"
            else "",
            exercises = exercises,
            estimatedMinutes = ceil(totalSeconds / 60.0).toInt().coerceAtLeast(1),
            targetMuscles = ordered.flatMap { it.exercise.primaryMuscles }.distinct(),
            equipment = ordered.flatMap { it.exercise.equipment }.distinct(),
            spaceRequired = space,
            difficulty = ordered.maxOf { it.exercise.difficulty },
            goal = goal,
            isCustom = false,
        )
    }

    /** Ajusta series, repeticiones/segundos y descanso del catálogo según el objetivo. */
    private fun plan(ex: Exercise, anchor: MuscleGroup, goal: WorkoutGoal): Planned {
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
        return Planned(ex, anchor, sets, amount, rest, setSeconds)
    }

    private fun goalLabel(goal: WorkoutGoal) = when (goal) {
        WorkoutGoal.STRENGTH -> "Fuerza"
        WorkoutGoal.HYPERTROPHY -> "Hipertrofia"
        WorkoutGoal.ENDURANCE -> "Resistencia"
        WorkoutGoal.MOBILITY -> "Movilidad"
    }

    private fun buildRoutineName(goal: WorkoutGoal, muscles: List<MuscleGroup>): String {
        val goalName = goalLabel(goal)
        return when {
            muscles.isEmpty() -> "$goalName · Cuerpo completo"
            muscles.size <= 2 -> "$goalName · ${muscles.joinToString(" & ") { it.displayName }}"
            else -> "$goalName · ${muscles.take(2).joinToString(" & ") { it.displayName }} +${muscles.size - 2}"
        }
    }

    private companion object {
        const val MAX_EXERCISES = 12
        val FULL_BODY_FOCUS = listOf(
            MuscleGroup.CUADRICEPS, MuscleGroup.PECHO, MuscleGroup.ESPALDA, MuscleGroup.GLUTEOS,
            MuscleGroup.HOMBROS, MuscleGroup.ABDOMEN, MuscleGroup.ISQUIOTIBIALES,
        )
    }
}
