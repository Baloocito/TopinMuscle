package cl.topingames.topinmuscle.presentation.ui.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.ExerciseRepository
import cl.topingames.topinmuscle.data.repository.ProfileRepository
import cl.topingames.topinmuscle.data.repository.RoutineRepository
import cl.topingames.topinmuscle.data.repository.WorkoutSessionRepository
import cl.topingames.topinmuscle.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID
import javax.inject.Inject

/** Lo que hiciste la última vez en un ejercicio y qué probar hoy. */
data class ExerciseHint(val last: String, val suggestion: String?)

data class WorkoutUiState(
    val hints: Map<String, ExerciseHint> = emptyMap(),
    val routine: Routine? = null,
    val activeWorkout: ActiveWorkout? = null,
    val isLoading: Boolean = true,
    val isFinished: Boolean = false,
    val savedSession: Boolean = true,
    val restTimerSeconds: Int = 0,
    val isResting: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val routineRepo: RoutineRepository,
    private val exerciseRepo: ExerciseRepository,
    private val sessionRepo: WorkoutSessionRepository,
    private val profileRepo: ProfileRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val routineId: String? = savedStateHandle["routineId"]

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    val tabataEnabled: StateFlow<Boolean> = profileRepo.tabataEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setTabata(enabled: Boolean) {
        viewModelScope.launch { profileRepo.setTabataEnabled(enabled) }
    }

    private var restTimerJob: Job? = null
    private val startTimeMs = System.currentTimeMillis()

    init {
        loadRoutine()
    }

    private fun loadRoutine() {
        viewModelScope.launch {
            if (routineId == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "No se especificó rutina") }
                return@launch
            }
            val routine = routineRepo.getRoutineById(routineId)
            if (routine == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Rutina no encontrada") }
                return@launch
            }
            val lastByExercise = mutableMapOf<String, CompletedExercise>()
            sessionRepo.getAllSessions().first().forEach { session ->   // del más reciente al más antiguo
                session.exercises.forEach { ce -> lastByExercise.putIfAbsent(ce.exerciseId, ce) }
            }
            val hints = mutableMapOf<String, ExerciseHint>()
            val activeExercises = routine.exercises.sortedBy { it.order }.mapNotNull { re ->
                exerciseRepo.findById(re.exerciseId)?.let { ex ->
                    val last = lastByExercise[ex.id]
                    if (last != null) buildHint(ex, re.reps, last)?.let { hints[ex.id] = it }
                    val prefill = last?.sets?.lastOrNull { it.type != SetType.TABATA }?.weightKg ?: 0f
                    ActiveExercise(
                        exercise = ex,
                        targetSets = re.sets,
                        targetReps = re.reps,
                        restSeconds = re.restSeconds,
                        sets = (1..re.sets).map { setNum ->
                            ActiveSet(
                                setNumber = setNum,
                                repsCompleted = re.reps,
                                weightKg = if (ex.usesWeight || ex.usesBand) prefill else 0f,
                            )
                        },
                    )
                }
            }
            if (activeExercises.isEmpty()) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Esta rutina usa ejercicios que ya no existen. Genera una nueva.")
                }
                return@launch
            }
            val activeWorkout = ActiveWorkout(routine = routine, exercises = activeExercises)
            routineRepo.markAsUsed(routineId)
            _uiState.update { it.copy(routine = routine, activeWorkout = activeWorkout, hints = hints, isLoading = false) }
        }
    }

    fun completeSet(exerciseIndex: Int, setIndex: Int, repsCompleted: Int, weightKg: Float = 0f, startRest: Boolean = true, type: SetType = SetType.NORMAL) {
        val workout = _uiState.value.activeWorkout ?: return
        val exercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        if (setIndex !in exercise.sets.indices) return
        val newSets = exercise.sets.toMutableList().also {
            it[setIndex] = it[setIndex].copy(repsCompleted = repsCompleted, weightKg = weightKg, completed = true)
        }
        val newExercises = workout.exercises.toMutableList().also {
            it[exerciseIndex] = exercise.copy(sets = newSets)
        }
        if (startRest) startRestTimer(exercise.restSeconds)
        _uiState.update { it.copy(activeWorkout = workout.copy(exercises = newExercises)) }
    }

    private fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _uiState.update { it.copy(isResting = true, restTimerSeconds = seconds) }
        restTimerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000)
                remaining--
                _uiState.update { it.copy(restTimerSeconds = remaining) }
            }
            _uiState.update { it.copy(isResting = false, restTimerSeconds = 0) }
        }
    }

    fun skipRest() {
        restTimerJob?.cancel()
        _uiState.update { it.copy(isResting = false, restTimerSeconds = 0) }
    }

    fun nextExercise() {
        val workout = _uiState.value.activeWorkout ?: return
        val nextIndex = workout.currentExerciseIndex + 1
        if (nextIndex >= workout.exercises.size) {
            finishWorkout()
        } else {
            skipRest()
            _uiState.update {
                it.copy(activeWorkout = workout.copy(currentExerciseIndex = nextIndex))
            }
        }
    }

    fun finishWorkout() {
        val workout = _uiState.value.activeWorkout ?: return
        val routine = workout.routine
        skipRest()

        viewModelScope.launch {
            val endTime = System.currentTimeMillis()
            val durationMin = ((endTime - startTimeMs) / 60000).toInt().coerceAtLeast(1)

            val completedExercises = workout.exercises.mapNotNull { ae ->
                val completedSets = ae.sets.filter { it.completed }.map { s ->
                    CompletedSet(
                        setNumber = s.setNumber,
                        repsCompleted = s.repsCompleted,
                        weightKg = s.weightKg,
                        type = s.type,
                    )
                }
                if (completedSets.isEmpty()) return@mapNotNull null
                val volume = if (ae.exercise.usesWeight)
                    completedSets.filter { it.type != SetType.TABATA }.sumOf { (it.repsCompleted * it.weightKg).toDouble() }.toFloat()
                else 0f
                CompletedExercise(
                    exerciseId = ae.exercise.id,
                    exerciseName = ae.exercise.name,
                    sets = completedSets,
                    totalVolume = volume,
                )
            }

            if (completedExercises.isEmpty()) {
                _uiState.update { it.copy(isFinished = true, savedSession = false) }
                return@launch
            }
            val session = WorkoutSession(
                id = UUID.randomUUID().toString(),
                routineId = routine.id,
                routineName = routine.name,
                startTimeMs = startTimeMs,
                endTimeMs = endTime,
                durationMinutes = durationMin,
                exercises = completedExercises,
                totalVolume = completedExercises.sumOf { it.totalVolume.toDouble() }.toFloat(),
                totalSets = completedExercises.sumOf { it.sets.size },
            )
            sessionRepo.saveSession(session)
            _uiState.update { it.copy(isFinished = true, savedSession = true) }
        }
    }

    private fun buildHint(ex: Exercise, targetReps: Int, last: CompletedExercise): ExerciseHint? {
        val sets = last.sets
        if (sets.isEmpty()) return null
        if (sets.all { it.type == SetType.TABATA }) {
            return ExerciseHint("${sets.size} series Tabata de ${sets.first().repsCompleted} s", null)
        }
        val n = sets.size
        val minReps = sets.minOf { it.repsCompleted }
        val maxReps = sets.maxOf { it.repsCompleted }
        val amount = if (minReps == maxReps) "$minReps" else "$minReps–$maxReps"
        val unit = if (ex.isTimed) " s" else " reps"
        val maxKg = sets.maxOf { it.weightKg }
        val levels = listOf("suave", "media", "fuerte")
        val lastText = when {
            ex.usesWeight && maxKg > 0 -> "$n×$amount$unit con ${fmtKg(maxKg)} kg"
            ex.usesBand && maxKg in 1f..3f -> "$n×$amount$unit con banda ${levels[maxKg.toInt() - 1]}"
            else -> "$n×$amount$unit"
        }
        val met = minReps >= targetReps
        val harder = ex.harderVariantId?.let { exerciseRepo.findById(it) }
        val suggestion = when {
            !met -> null
            ex.usesWeight -> "Cumpliste todas las reps: prueba subir 1–2 kg."
            ex.usesBand && maxKg < 3f -> "Cumpliste todas las reps: prueba una banda más fuerte."
            ex.isTimed -> "Cumpliste el tiempo: prueba ${targetReps + 5} s."
            harder != null && minReps >= targetReps + 3 ->
                "Te quedó fácil: prueba la variante más difícil, ${harder.name}."
            else -> "Cumpliste todas las reps: hoy intenta ${targetReps + 2}."
        }
        return ExerciseHint(lastText, suggestion)
    }

    private fun fmtKg(kg: Float) = if (kg % 1f == 0f) kg.toInt().toString() else kg.toString()
}
