package cl.topingames.topinmuscle.data.db

import androidx.room.TypeConverter
import cl.topingames.topinmuscle.domain.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class Converters {

    // MuscleGroup list
    @TypeConverter fun musclesFromJson(value: String): List<MuscleGroup> =
        json.decodeFromString(value)
    @TypeConverter fun musclesToJson(list: List<MuscleGroup>): String =
        json.encodeToString(list)

    // Equipment list
    @TypeConverter fun equipmentFromJson(value: String): List<Equipment> =
        json.decodeFromString(value)
    @TypeConverter fun equipmentToJson(list: List<Equipment>): String =
        json.encodeToString(list)

    // RoutineExercise list
    @TypeConverter fun routineExercisesFromJson(value: String): List<RoutineExercise> =
        json.decodeFromString(value)
    @TypeConverter fun routineExercisesToJson(list: List<RoutineExercise>): String =
        json.encodeToString(list)

    // CompletedExercise list
    @TypeConverter fun completedExercisesFromJson(value: String): List<CompletedExercise> =
        json.decodeFromString(value)
    @TypeConverter fun completedExercisesToJson(list: List<CompletedExercise>): String =
        json.encodeToString(list)

    // Space
    @TypeConverter fun spaceFromString(value: String): Space = Space.valueOf(value)
    @TypeConverter fun spaceToString(space: Space): String = space.name

    // DifficultyLevel
    @TypeConverter fun difficultyFromString(value: String): DifficultyLevel = DifficultyLevel.valueOf(value)
    @TypeConverter fun difficultyToString(d: DifficultyLevel): String = d.name

    // WorkoutGoal
    @TypeConverter fun goalFromString(value: String): WorkoutGoal = WorkoutGoal.valueOf(value)
    @TypeConverter fun goalToString(g: WorkoutGoal): String = g.name
}
