package cl.topingames.topinmuscle.data.db

import cl.topingames.topinmuscle.domain.model.*

/**
 * Base de datos en memoria de ejercicios.
 * Sin internet, sin JSON externo — 100% offline en código.
 * Phase 2: animationKey conectará con el avatar .glb de Tripo3D.
 */
object ExerciseData {

    val all: List<Exercise> = listOf(

        // ── PECHO ────────────────────────────────────────────────
        Exercise(
            id = "push_up",
            name = "Flexiones",
            muscleGroups = listOf(MuscleGroup.PECHO, MuscleGroup.TRICEPS, MuscleGroup.HOMBROS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "push_up",
            techniqueNotes = "Mantén el cuerpo recto como tabla. Codos a 45° del cuerpo.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "push_up_incline",
            name = "Flexiones Inclinadas",
            muscleGroups = listOf(MuscleGroup.PECHO, MuscleGroup.TRICEPS),
            equipment = listOf(Equipment.CHAIR),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "push_up_incline",
            techniqueNotes = "Manos en la silla. Trabaja la parte baja del pecho.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "push_up_diamond",
            name = "Flexiones Diamante",
            muscleGroups = listOf(MuscleGroup.PECHO, MuscleGroup.TRICEPS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "push_up_diamond",
            techniqueNotes = "Manos juntas formando diamante. Mayor énfasis en tríceps.",
            defaultSets = 3, defaultReps = 10, defaultRestSeconds = 75,
        ),

        // ── HOMBROS ──────────────────────────────────────────────
        Exercise(
            id = "pike_push_up",
            name = "Flexión Pica",
            muscleGroups = listOf(MuscleGroup.HOMBROS, MuscleGroup.TRICEPS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "pike_push_up",
            techniqueNotes = "Caderas arriba en V. Cabeza hacia el suelo.",
            defaultSets = 3, defaultReps = 10, defaultRestSeconds = 75,
        ),
        Exercise(
            id = "wall_shoulder_press",
            name = "Press Pared",
            muscleGroups = listOf(MuscleGroup.HOMBROS),
            equipment = listOf(Equipment.WALL),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "wall_shoulder_press",
            techniqueNotes = "De pie contra la pared. Empuja hacia arriba controlado.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── BÍCEPS ────────────────────────────────────────────────
        Exercise(
            id = "curl_mancuernas",
            name = "Curl de Bíceps",
            muscleGroups = listOf(MuscleGroup.BICEPS),
            equipment = listOf(Equipment.DUMBBELLS),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "curl_dumbbell",
            techniqueNotes = "Codos pegados al cuerpo. Supina la muñeca al subir.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60,
            isBodyweight = false,
        ),
        Exercise(
            id = "curl_banda",
            name = "Curl con Banda",
            muscleGroups = listOf(MuscleGroup.BICEPS),
            equipment = listOf(Equipment.RESISTANCE_BAND),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "curl_band",
            techniqueNotes = "Pisa la banda. Mantén tensión constante.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── TRÍCEPS ───────────────────────────────────────────────
        Exercise(
            id = "dips_silla",
            name = "Fondos en Silla",
            muscleGroups = listOf(MuscleGroup.TRICEPS, MuscleGroup.PECHO),
            equipment = listOf(Equipment.CHAIR),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "dips_chair",
            techniqueNotes = "Manos en el borde. Baja lentamente. Espalda pegada a la silla.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "overhead_tricep_band",
            name = "Press Tríceps Cabeza",
            muscleGroups = listOf(MuscleGroup.TRICEPS),
            equipment = listOf(Equipment.RESISTANCE_BAND),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "overhead_tricep",
            techniqueNotes = "Sujeta la banda detrás de la cabeza. Extiende completamente.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── ABDOMEN ───────────────────────────────────────────────
        Exercise(
            id = "crunch",
            name = "Crunch Abdominal",
            muscleGroups = listOf(MuscleGroup.ABDOMEN),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "crunch",
            techniqueNotes = "No jales el cuello. Contrae el abdomen al subir.",
            defaultSets = 3, defaultReps = 20, defaultRestSeconds = 45,
        ),
        Exercise(
            id = "plank",
            name = "Plancha",
            muscleGroups = listOf(MuscleGroup.ABDOMEN, MuscleGroup.LUMBAR),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "plank",
            techniqueNotes = "Cuerpo recto. No dejes caer las caderas.",
            defaultSets = 3, defaultReps = 30, defaultRestSeconds = 60,  // reps = segundos
        ),
        Exercise(
            id = "mountain_climber",
            name = "Escalador",
            muscleGroups = listOf(MuscleGroup.ABDOMEN, MuscleGroup.OBLICUOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "mountain_climber",
            techniqueNotes = "Caderas estables. Alterna rápido.",
            defaultSets = 3, defaultReps = 20, defaultRestSeconds = 60,
        ),

        // ── OBLICUOS ──────────────────────────────────────────────
        Exercise(
            id = "russian_twist",
            name = "Russian Twist",
            muscleGroups = listOf(MuscleGroup.OBLICUOS, MuscleGroup.ABDOMEN),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "russian_twist",
            techniqueNotes = "Talones levantados para mayor dificultad.",
            defaultSets = 3, defaultReps = 20, defaultRestSeconds = 45,
        ),
        Exercise(
            id = "side_plank",
            name = "Plancha Lateral",
            muscleGroups = listOf(MuscleGroup.OBLICUOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "side_plank",
            techniqueNotes = "Caderas en línea recta. 30 seg cada lado.",
            defaultSets = 3, defaultReps = 30, defaultRestSeconds = 45,
        ),

        // ── ESPALDA ───────────────────────────────────────────────
        Exercise(
            id = "pull_up",
            name = "Dominadas",
            muscleGroups = listOf(MuscleGroup.ESPALDA, MuscleGroup.BICEPS),
            equipment = listOf(Equipment.PULL_UP_BAR),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "pull_up",
            techniqueNotes = "Baja hasta brazos extendidos. Pecho al frente al subir.",
            defaultSets = 3, defaultReps = 8, defaultRestSeconds = 90,
        ),
        Exercise(
            id = "row_band",
            name = "Remo con Banda",
            muscleGroups = listOf(MuscleGroup.ESPALDA, MuscleGroup.BICEPS, MuscleGroup.TRAPECIOS),
            equipment = listOf(Equipment.RESISTANCE_BAND),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "row_band",
            techniqueNotes = "Fija la banda en puerta o poste. Codos hacia atrás.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "superman",
            name = "Superman",
            muscleGroups = listOf(MuscleGroup.LUMBAR, MuscleGroup.ESPALDA),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "superman",
            techniqueNotes = "Levanta brazos y piernas al mismo tiempo. Pausa arriba.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── TRAPECIOS ─────────────────────────────────────────────
        Exercise(
            id = "shrugs_mancuernas",
            name = "Encogimientos",
            muscleGroups = listOf(MuscleGroup.TRAPECIOS),
            equipment = listOf(Equipment.DUMBBELLS),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "shrugs",
            techniqueNotes = "Sube los hombros hacia las orejas. No gires.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
            isBodyweight = false,
        ),

        // ── LUMBAR ────────────────────────────────────────────────
        Exercise(
            id = "glute_bridge",
            name = "Puente de Glúteos",
            muscleGroups = listOf(MuscleGroup.LUMBAR, MuscleGroup.GLUTEOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "glute_bridge",
            techniqueNotes = "Aprieta glúteos al tope. Pausa 2 segundos arriba.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── CUÁDRICEPS ────────────────────────────────────────────
        Exercise(
            id = "squat",
            name = "Sentadilla",
            muscleGroups = listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "squat",
            techniqueNotes = "Rodillas no pasan los pies. Pecho erguido.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "lunge",
            name = "Estocadas",
            muscleGroups = listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS, MuscleGroup.ISQUIOTIBIALES),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "lunge",
            techniqueNotes = "Rodilla trasera cerca del suelo. Tronco vertical.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60,
        ),
        Exercise(
            id = "wall_sit",
            name = "Sentadilla en Pared",
            muscleGroups = listOf(MuscleGroup.CUADRICEPS),
            equipment = listOf(Equipment.WALL),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "wall_sit",
            techniqueNotes = "Rodillas a 90°. Aguanta el tiempo indicado.",
            defaultSets = 3, defaultReps = 45, defaultRestSeconds = 60,  // reps = segundos
        ),
        Exercise(
            id = "jump_squat",
            name = "Sentadilla con Salto",
            muscleGroups = listOf(MuscleGroup.CUADRICEPS, MuscleGroup.GLUTEOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.LARGE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "jump_squat",
            techniqueNotes = "Aterriza suave doblando rodillas. Alta intensidad.",
            defaultSets = 3, defaultReps = 10, defaultRestSeconds = 90,
        ),

        // ── GLÚTEOS ───────────────────────────────────────────────
        Exercise(
            id = "hip_thrust",
            name = "Hip Thrust",
            muscleGroups = listOf(MuscleGroup.GLUTEOS, MuscleGroup.ISQUIOTIBIALES),
            equipment = listOf(Equipment.BENCH),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "hip_thrust",
            techniqueNotes = "Hombros en el banco. Empuja con talones.",
            defaultSets = 4, defaultReps = 12, defaultRestSeconds = 90,
        ),
        Exercise(
            id = "donkey_kicks",
            name = "Patada de Burro",
            muscleGroups = listOf(MuscleGroup.GLUTEOS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "donkey_kicks",
            techniqueNotes = "Rodilla a 90°. No arquees la espalda.",
            defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45,
        ),

        // ── ISQUIOTIBIALES ────────────────────────────────────────
        Exercise(
            id = "deadlift_mancuernas",
            name = "Peso Muerto Mancuernas",
            muscleGroups = listOf(MuscleGroup.ISQUIOTIBIALES, MuscleGroup.LUMBAR, MuscleGroup.GLUTEOS),
            equipment = listOf(Equipment.DUMBBELLS),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.INTERMEDIATE,
            animationKey = "deadlift_dumbbell",
            techniqueNotes = "Espalda recta. Baja las mancuernas pegadas a las piernas.",
            defaultSets = 3, defaultReps = 12, defaultRestSeconds = 90,
            isBodyweight = false,
        ),
        Exercise(
            id = "nordic_curl",
            name = "Curl Nórdico",
            muscleGroups = listOf(MuscleGroup.ISQUIOTIBIALES),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.ADVANCED,
            animationKey = "nordic_curl",
            techniqueNotes = "Fija pies bajo mueble. Baja lento controlando con isquios.",
            defaultSets = 3, defaultReps = 6, defaultRestSeconds = 120,
        ),

        // ── PANTORRILLAS ──────────────────────────────────────────
        Exercise(
            id = "calf_raise",
            name = "Elevación de Talones",
            muscleGroups = listOf(MuscleGroup.PANTORRILLAS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.SMALL,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "calf_raise",
            techniqueNotes = "Lento al bajar. Usa escalón para mayor rango.",
            defaultSets = 4, defaultReps = 20, defaultRestSeconds = 45,
        ),
        Exercise(
            id = "jump_rope_sim",
            name = "Salto Simulado",
            muscleGroups = listOf(MuscleGroup.PANTORRILLAS),
            equipment = listOf(Equipment.NONE),
            spaceRequired = Space.MEDIUM,
            difficulty = DifficultyLevel.BEGINNER,
            animationKey = "jump_rope",
            techniqueNotes = "Aterriza siempre en la punta del pie.",
            defaultSets = 3, defaultReps = 60, defaultRestSeconds = 60,
        ),
    )

    fun findById(id: String) = all.firstOrNull { it.id == id }

    fun forMuscle(muscle: MuscleGroup) = all.filter { muscle in it.muscleGroups }

    fun forEquipment(available: List<Equipment>) =
        all.filter { ex -> ex.equipment.all { it in available || it == Equipment.NONE } }
}
