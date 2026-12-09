package cl.topingames.topinmuscle.domain.model

data class UserProfile(
    val name: String = "",
    val weightKg: Float? = null,
    val heightCm: Int? = null,
    val goal: WorkoutGoal = WorkoutGoal.HYPERTROPHY,
)
