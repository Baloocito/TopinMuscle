package cl.topingames.topinmuscle.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.ExerciseRepository
import cl.topingames.topinmuscle.data.repository.ProfileRepository
import cl.topingames.topinmuscle.data.repository.RoutineRepository
import cl.topingames.topinmuscle.data.repository.WorkoutSessionRepository
import cl.topingames.topinmuscle.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val recentRoutines: List<Routine> = emptyList(),
    val totalWorkouts: Int = 0,
    val currentStreak: Int = 0,
    val totalMinutes: Int = 0,
    val weeklyVolume: List<Pair<String, Float>> = emptyList(),
    val isLoading: Boolean = true,
    val userName: String = "",
    val showGenerateSheet: Boolean = false,
    // Generator form state
    val selectedSpace: Space = Space.MEDIUM,
    val selectedEquipment: List<Equipment> = listOf(Equipment.NONE),
    val selectedGoal: WorkoutGoal = WorkoutGoal.HYPERTROPHY,
    val selectedMinutes: Int = 30,
    val selectedMuscles: List<MuscleGroup> = emptyList(),
    val generatedRoutine: Routine? = null,
    val isGenerating: Boolean = false,
    val generateError: String? = null,
    val previewLines: List<String> = emptyList(),
)

/** Al cambiar cualquier opción, el resultado anterior deja de valer y se puede generar de nuevo. */
private fun HomeUiState.withOptionsChanged() =
    copy(generatedRoutine = null, previewLines = emptyList(), generateError = null)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val routineRepo: RoutineRepository,
    private val sessionRepo: WorkoutSessionRepository,
    private val profileRepo: ProfileRepository,
    private val exerciseRepo: ExerciseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepo.profile.collect { p ->
                _uiState.update { it.copy(userName = p.name) }
            }
        }
        viewModelScope.launch {
            combine(
                routineRepo.getAllRoutines(),
                sessionRepo.getTotalWorkouts(),
                sessionRepo.getTotalMinutes(),
            ) { routines, workouts, minutes ->
                Triple(routines, workouts, minutes)
            }.collect { (routines, workouts, minutes) ->
                val streak = sessionRepo.getCurrentStreak()
                val weekly = sessionRepo.getWeeklyVolume()
                _uiState.update {
                    it.copy(
                        recentRoutines = routines.take(5),
                        totalWorkouts = workouts,
                        currentStreak = streak,
                        totalMinutes = minutes ?: 0,
                        weeklyVolume = weekly,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun showGenerateSheet() = _uiState.update { it.copy(showGenerateSheet = true) }
    fun hideGenerateSheet() = _uiState.update { it.copy(showGenerateSheet = false, generatedRoutine = null) }

    fun setSpace(space: Space) = _uiState.update { it.copy(selectedSpace = space).withOptionsChanged() }
    fun setGoal(goal: WorkoutGoal) = _uiState.update { it.copy(selectedGoal = goal).withOptionsChanged() }
    fun setMinutes(minutes: Int) = _uiState.update { it.copy(selectedMinutes = minutes).withOptionsChanged() }

    fun toggleEquipment(eq: Equipment) = _uiState.update {
        val current = it.selectedEquipment.toMutableList()
        if (eq in current) current.remove(eq) else current.add(eq)
        it.copy(selectedEquipment = current).withOptionsChanged()
    }

    fun toggleMuscle(muscle: MuscleGroup) = _uiState.update {
        val current = it.selectedMuscles.toMutableList()
        if (muscle in current) current.remove(muscle) else current.add(muscle)
        it.copy(selectedMuscles = current).withOptionsChanged()
    }

    fun toggleCluster(cluster: MuscleCluster) = _uiState.update {
        val current = it.selectedMuscles.toMutableList()
        if (cluster.muscles.all { m -> m in current }) {
            current.removeAll(cluster.muscles.toSet())
        } else {
            cluster.muscles.forEach { m -> if (m !in current) current.add(m) }
        }
        it.copy(selectedMuscles = current).withOptionsChanged()
    }

    fun generateRoutine() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, generateError = null) }
            val state = _uiState.value
            val routine = routineRepo.generateRoutine(
                availableEquipment = state.selectedEquipment,
                space = state.selectedSpace,
                goal = state.selectedGoal,
                targetMinutes = state.selectedMinutes,
                targetMuscles = state.selectedMuscles,
            )
            val lines = routine?.exercises?.map { re ->
                val ex = exerciseRepo.findById(re.exerciseId)
                "${ex?.name ?: re.exerciseId} · ${re.sets}×${re.reps}${if (ex?.isTimed == true) "s" else ""}"
            } ?: emptyList()
            _uiState.update {
                it.copy(
                    previewLines = lines,
                    generatedRoutine = routine,
                    isGenerating = false,
                    generateError = if (routine == null) "No hay ejercicios para esa combinación. Prueba con más equipo, más espacio o menos músculos." else null,
                )
            }
        }
    }

    /** Guarda la rutina generada y recién entonces navega a entrenar. */
    fun saveAndStart(onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.value.generatedRoutine?.let { routine ->
                routineRepo.saveRoutine(routine)
                _uiState.update { it.copy(showGenerateSheet = false, generatedRoutine = null) }
                onSaved(routine.id)
            }
        }
    }

    fun saveGeneratedRoutine() {
        viewModelScope.launch {
            _uiState.value.generatedRoutine?.let { routine ->
                routineRepo.saveRoutine(routine)
                _uiState.update { it.copy(showGenerateSheet = false, generatedRoutine = null) }
            }
        }
    }
}
