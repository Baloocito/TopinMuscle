package cl.topingames.topinmuscle.domain.model

import kotlinx.serialization.Serializable

// ─── Enums ───────────────────────────────────────────────────────────────────

enum class MuscleGroup(val displayName: String, val side: BodySide) {
    PECHO("Pecho", BodySide.FRONT),
    HOMBROS("Hombros", BodySide.FRONT),
    BICEPS("Bíceps", BodySide.FRONT),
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
    PULL_UP_BAR,    // barra de dominadas
    BENCH,          // banco
}

enum class WorkoutGoal { STRENGTH, HYPERTROPHY, ENDURANCE, MOBILITY }

enum class DifficultyLevel { BEGINNER, INTERMEDIATE, ADVANCED }

enum class SetType { NORMAL, WARMUP, DROPSET, FAILURE }

// ─── Exercise ────────────────────────────────────────────────────────────────

@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val muscleGroups: List<MuscleGroup>,
    val equipment: List<Equipment>,
    val spaceRequired: Space,
    val difficulty: DifficultyLevel,
    val animationKey: String,           // key para el avatar (Phase 2)
    val techniqueNotes: String = "",
    val defaultSets: Int = 3,
    val defaultReps: Int = 12,
    val defaultRestSeconds: Int = 60,
    val isBodyweight: Boolean = true,
)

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
    var repsCompleted: Int = 0,
    var weightKg: Float = 0f,
    var completed: Boolean = false,
)

data class ActiveExercise(
    val exercise: Exercise,
    val targetSets: Int,
    val targetReps: Int,
    val restSeconds: Int,
    val sets: MutableList<ActiveSet> = mutableListOf(),
    var currentSetIndex: Int = 0,
)

data class ActiveWorkout(
    val routine: Routine,
    val exercises: List<ActiveExercise>,
    val startTimeMs: Long = System.currentTimeMillis(),
    var currentExerciseIndex: Int = 0,
    var isResting: Boolean = false,
    var restRemainingSeconds: Int = 0,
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
