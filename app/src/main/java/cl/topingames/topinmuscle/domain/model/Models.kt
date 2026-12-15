package cl.topingames.topinmuscle.domain.model

import kotlinx.serialization.Serializable

// ─── Enums ───────────────────────────────────────────────────────────────────

enum class MuscleGroup(val displayName: String, val side: BodySide) {
    PECHO("Pecho", BodySide.FRONT),
    HOMBROS("Hombros", BodySide.FRONT),
    BICEPS("Bíceps", BodySide.FRONT),
    ANTEBRAZOS("Antebrazos", BodySide.FRONT),
    TRICEPS("Tríceps", BodySide.FRONT),
    ABDOMEN("Abdomen", BodySide.FRONT),
    OBLICUOS("Oblicuos", BodySide.FRONT),
    CUADRICEPS("Cuádriceps", BodySide.FRONT),
    ESPALDA("Espalda", BodySide.BACK),
    TRAPECIOS("Trapecios", BodySide.BACK),
    LUMBAR("Lumbar", BodySide.BACK),
    GLUTEOS("Glúteos", BodySide.BACK),
    ISQUIOTIBIALES("Isquiotibiales", BodySide.BACK),
    PANTORRILLAS("Pantorrillas", BodySide.BACK),
}

enum class BodySide { FRONT, BACK }

/** Atajos para elegir varios músculos de una vez. */
enum class MuscleCluster(val displayName: String, val muscles: List<MuscleGroup>) {
    PIERNA("Pierna", listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS, MuscleGroup.ISQUIOTIBIALES, MuscleGroup.PANTORRILLAS)),
    BRAZOS("Brazos", listOf(MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.ANTEBRAZOS)),
    CORE("Core", listOf(MuscleGroup.ABDOMEN, MuscleGroup.OBLICUOS, MuscleGroup.LUMBAR)),
    TORSO("Torso", listOf(MuscleGroup.PECHO, MuscleGroup.ESPALDA, MuscleGroup.HOMBROS, MuscleGroup.TRAPECIOS)),
}

enum class Space {
    SMALL,      // sin espacio — silla, pared
    MEDIUM,     // alfombra de yoga
    LARGE,      // sala despejada
}

enum class Equipment {
    NONE,           // solo cuerpo
    CHAIR,          // silla
    WALL,           // pared
    DUMBBELLS,      // mancuernas
    RESISTANCE_BAND,// bandas
    BARBELL,        // barra
    BENCH,          // banco
    GRIPPERS,       // pinzas de mano
    TABLE,          // mesa firme
    TOWEL,          // toalla
}

enum class WorkoutGoal { STRENGTH, HYPERTROPHY, ENDURANCE, MOBILITY }

enum class DifficultyLevel { BEGINNER, INTERMEDIATE, ADVANCED }

enum class SetType { NORMAL, WARMUP, DROPSET, FAILURE, TABATA }

// ─── Exercise ────────────────────────────────────────────────────────────────

/**
 * Ejercicio del catálogo (assets/ejercicios.json).
 * Si [isTimed], [defaultReps] son segundos (isométricos) en vez de repeticiones.
 */
data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscles: List<MuscleGroup>,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: List<Equipment>,
    val spaceRequired: Space,
    val difficulty: DifficultyLevel,
    val isCompound: Boolean = false,
    val isTimed: Boolean = false,
    val defaultSets: Int = 3,
    val defaultReps: Int = 12,
    val defaultRestSeconds: Int = 45,
    val setDurationSeconds: Int = 40,   // tiempo estimado de ejecución de un set
    val techniqueNotes: String = "",
    val steps: List<String> = emptyList(),
    val harderVariantId: String? = null, // siguiente ejercicio más difícil de la misma familia
    val animationKey: String = id,      // clave del avatar (Phase 2)
) {
    val muscleGroups: List<MuscleGroup> get() = primaryMuscles + secondaryMuscles

    /** Se registra en kg (mancuernas o barra). */
    val usesWeight: Boolean get() = !isTimed && equipment.any { it == Equipment.DUMBBELLS || it == Equipment.BARBELL }

    /** Se registra como nivel suave/media/fuerte (bandas o pinzas). */
    val usesBand: Boolean get() = !isTimed && !usesWeight && equipment.any { it == Equipment.RESISTANCE_BAND || it == Equipment.GRIPPERS }
}

// ─── Routine / Split ─────────────────────────────────────────────────────────

@Serializable
data class RoutineExercise(
    val exerciseId: String,
    val sets: Int,
    val reps: Int,
    val restSeconds: Int,
    val notes: String = "",
    val order: Int,
)

@Serializable
data class Routine(
    val id: String,
    val name: String,
    val description: String,
    val exercises: List<RoutineExercise>,
    val estimatedMinutes: Int,
    val targetMuscles: List<MuscleGroup>,
    val equipment: List<Equipment>,
    val spaceRequired: Space,
    val difficulty: DifficultyLevel,
    val goal: WorkoutGoal,
    val isCustom: Boolean = false,
)

// ─── Active Workout (in-session state) ───────────────────────────────────────

data class ActiveSet(
    val setNumber: Int,
    val type: SetType = SetType.NORMAL,
    val repsCompleted: Int = 0,
    val weightKg: Float = 0f,
    val completed: Boolean = false,
)

data class ActiveExercise(
    val exercise: Exercise,
    val targetSets: Int,
    val targetReps: Int,
    val restSeconds: Int,
    val sets: List<ActiveSet> = emptyList(),
    val currentSetIndex: Int = 0,
)

data class ActiveWorkout(
    val routine: Routine,
    val exercises: List<ActiveExercise>,
    val startTimeMs: Long = System.currentTimeMillis(),
    val currentExerciseIndex: Int = 0,
    val isResting: Boolean = false,
    val restRemainingSeconds: Int = 0,
)

// ─── History ─────────────────────────────────────────────────────────────────

@Serializable
data class CompletedSet(
    val setNumber: Int,
    val repsCompleted: Int,
    val weightKg: Float,
    val type: SetType,
)

@Serializable
data class CompletedExercise(
    val exerciseId: String,
    val exerciseName: String,
    val sets: List<CompletedSet>,
    val totalVolume: Float,     // sets × reps × weight
)

@Serializable
data class WorkoutSession(
    val id: String,
    val routineId: String,
    val routineName: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationMinutes: Int,
    val exercises: List<CompletedExercise>,
    val totalVolume: Float,
    val totalSets: Int,
    val notes: String = "",
)
