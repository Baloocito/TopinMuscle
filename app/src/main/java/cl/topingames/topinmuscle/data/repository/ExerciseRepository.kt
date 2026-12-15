package cl.topingames.topinmuscle.data.repository

import android.content.Context
import android.util.Log
import cl.topingames.topinmuscle.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
internal data class ExerciseFile(
    val version: Int = 1,
    val ejercicios: List<ExerciseDto> = emptyList(),
)

@Serializable
internal data class ExerciseDto(
    val id: String,
    val nombre: String,
    @SerialName("musculos_primarios") val primarios: List<String>,
    @SerialName("musculos_secundarios") val secundarios: List<String> = emptyList(),
    val equipamiento: List<String>,
    val espacio: String,
    val nivel: String,
    val compuesto: Boolean = false,
    val tipo: String = "reps",
    val sets: Int = 3,
    val reps: Int = 0,
    @SerialName("tiempo_seg") val tiempoSeg: Int = 0,
    @SerialName("descanso_seg") val descansoSeg: Int = 45,
    @SerialName("duracion_set_seg") val duracionSetSeg: Int = 40,
    val tip: String = "",
    val pasos: List<String> = emptyList(),
    val progresion: String? = null,
)

/**
 * Catálogo de ejercicios, cargado desde assets/ejercicios.json.
 * Para agregar o editar ejercicios basta con cambiar ese archivo.
 */
@Singleton
class ExerciseRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val all: List<Exercise> by lazy { load() }

    fun findById(id: String): Exercise? = all.firstOrNull { it.id == id }

    private fun load(): List<Exercise> = try {
        val text = context.assets.open(FILE).bufferedReader().use { it.readText() }
        Json { ignoreUnknownKeys = true }
            .decodeFromString<ExerciseFile>(text)
            .ejercicios
            .mapNotNull { it.toDomain() }
    } catch (e: Exception) {
        Log.e(TAG, "No se pudo cargar $FILE", e)
        emptyList()
    }

    private fun ExerciseDto.toDomain(): Exercise? {
        val prim = primarios.map { muscles[it] ?: return warn(id, "músculo", it) }
        val sec = secundarios.map { muscles[it] ?: return warn(id, "músculo", it) }
        val equip = equipamiento.map { equipment[it] ?: return warn(id, "equipo", it) }
        val space = spaces[espacio] ?: return warn(id, "espacio", espacio)
        val level = levels[nivel] ?: return warn(id, "nivel", nivel)
        val timed = tipo == "tiempo"
        return Exercise(
            id = id,
            name = nombre,
            primaryMuscles = prim,
            secondaryMuscles = sec,
            equipment = equip,
            spaceRequired = space,
            difficulty = level,
            isCompound = compuesto,
            isTimed = timed,
            defaultSets = sets,
            defaultReps = if (timed) tiempoSeg else reps,
            defaultRestSeconds = descansoSeg,
            setDurationSeconds = duracionSetSeg,
            techniqueNotes = tip,
            steps = pasos,
            harderVariantId = progresion,
            animationKey = id,
        )
    }

    private fun warn(id: String, what: String, value: String): Exercise? {
        Log.w(TAG, "Ejercicio '$id' ignorado: $what desconocido '$value'")
        return null
    }

    private companion object {
        const val TAG = "ExerciseRepository"
        const val FILE = "ejercicios.json"

        val muscles = mapOf(
            "pecho" to MuscleGroup.PECHO, "hombros" to MuscleGroup.HOMBROS,
            "biceps" to MuscleGroup.BICEPS, "triceps" to MuscleGroup.TRICEPS,
            "antebrazos" to MuscleGroup.ANTEBRAZOS, "abdomen" to MuscleGroup.ABDOMEN,
            "oblicuos" to MuscleGroup.OBLICUOS, "cuadriceps" to MuscleGroup.CUADRICEPS,
            "espalda" to MuscleGroup.ESPALDA, "trapecios" to MuscleGroup.TRAPECIOS,
            "lumbar" to MuscleGroup.LUMBAR, "gluteos" to MuscleGroup.GLUTEOS,
            "isquiotibiales" to MuscleGroup.ISQUIOTIBIALES, "pantorrillas" to MuscleGroup.PANTORRILLAS,
        )
        val equipment = mapOf(
            "solo_cuerpo" to Equipment.NONE, "silla" to Equipment.CHAIR,
            "pared" to Equipment.WALL, "mancuernas" to Equipment.DUMBBELLS,
            "bandas" to Equipment.RESISTANCE_BAND, "barra" to Equipment.BARBELL,
            "banco" to Equipment.BENCH, "pinzas" to Equipment.GRIPPERS,
            "mesa" to Equipment.TABLE, "toalla" to Equipment.TOWEL,
        )
        val spaces = mapOf("minimo" to Space.SMALL, "mediano" to Space.MEDIUM, "amplio" to Space.LARGE)
        val levels = mapOf(
            "principiante" to DifficultyLevel.BEGINNER,
            "intermedio" to DifficultyLevel.INTERMEDIATE,
            "avanzado" to DifficultyLevel.ADVANCED,
        )
    }
}
