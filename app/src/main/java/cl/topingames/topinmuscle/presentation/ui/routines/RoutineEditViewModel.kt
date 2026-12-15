package cl.topingames.topinmuscle.presentation.ui.routines

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.ExerciseRepository
import cl.topingames.topinmuscle.data.repository.RoutineRepository
import cl.topingames.topinmuscle.domain.model.Exercise
import cl.topingames.topinmuscle.domain.model.Routine
import cl.topingames.topinmuscle.domain.model.RoutineExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

data class RoutineEditState(
    val loaded: Boolean = false,
    val notFound: Boolean = false,
    val name: String = "",
    val items: List<RoutineExercise> = emptyList(),
    val saved: Boolean = false,
) {
    val isEmpty get() = items.isEmpty()
}

@HiltViewModel
class RoutineEditViewModel @Inject constructor(
    private val routineRepo: RoutineRepository,
    val exerciseRepo: ExerciseRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val routineId: String? = savedStateHandle["routineId"]
    private var original: Routine? = null

    private val _state = MutableStateFlow(RoutineEditState())
    val state: StateFlow<RoutineEditState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val r = routineId?.let { routineRepo.getRoutineById(it) }
            if (r == null) {
                _state.update { it.copy(loaded = true, notFound = true) }
            } else {
                original = r
                _state.update {
                    it.copy(loaded = true, name = r.name, items = r.exercises.sortedBy { e -> e.order })
                }
            }
        }
    }

    val routine: Routine? get() = original

    fun exercise(id: String): Exercise? = exerciseRepo.findById(id)

    fun setName(name: String) = _state.update { it.copy(name = name) }

    fun move(index: Int, delta: Int) = _state.update {
        val to = index + delta
        if (index !in it.items.indices || to !in it.items.indices) return@update it
        val list = it.items.toMutableList()
        list.add(to, list.removeAt(index))
        it.copy(items = list)
    }

    fun remove(index: Int) = _state.update {
        it.copy(items = it.items.toMutableList().also { l -> if (index in l.indices) l.removeAt(index) })
    }

    fun changeSets(index: Int, delta: Int) = update(index) { it.copy(sets = (it.sets + delta).coerceIn(1, 10)) }

    fun changeReps(index: Int, delta: Int) = update(index) { it.copy(reps = (it.reps + delta).coerceIn(1, 120)) }

    fun replace(index: Int, exerciseId: String) {
        val ex = exercise(exerciseId) ?: return
        update(index) { it.copy(exerciseId = ex.id, sets = ex.defaultSets, reps = ex.defaultReps, restSeconds = ex.defaultRestSeconds) }
    }

    fun add(exerciseId: String) {
        val ex = exercise(exerciseId) ?: return
        _state.update {
            it.copy(items = it.items + RoutineExercise(ex.id, ex.defaultSets, ex.defaultReps, ex.defaultRestSeconds, order = it.items.size))
        }
    }

    private fun update(index: Int, f: (RoutineExercise) -> RoutineExercise) = _state.update {
        if (index !in it.items.indices) return@update it
        it.copy(items = it.items.toMutableList().also { l -> l[index] = f(l[index]) })
    }

    fun estimatedMinutes(items: List<RoutineExercise>): Int {
        val seconds = items.sumOf { re ->
            val ex = exercise(re.exerciseId) ?: return@sumOf 0
            val setSeconds = if (ex.isTimed) re.reps
            else (ex.setDurationSeconds * re.reps / ex.defaultReps.coerceAtLeast(1).toFloat()).toInt()
            re.sets * (setSeconds + re.restSeconds)
        }
        return ceil(seconds / 60.0).toInt().coerceAtLeast(1)
    }

    fun save() {
        val base = original ?: return
        val st = _state.value
        if (st.items.isEmpty()) return
        val exs = st.items.mapIndexed { i, re -> re.copy(order = i) }
        val catalog = exs.mapNotNull { exercise(it.exerciseId) }
        val updated = base.copy(
            name = st.name.trim().ifEmpty { base.name },
            exercises = exs,
            estimatedMinutes = estimatedMinutes(exs),
            targetMuscles = catalog.flatMap { it.primaryMuscles }.distinct(),
            equipment = catalog.flatMap { it.equipment }.distinct(),
            difficulty = catalog.maxOfOrNull { it.difficulty } ?: base.difficulty,
            isCustom = true,
        )
        viewModelScope.launch {
            routineRepo.updateRoutine(updated)
            _state.update { it.copy(saved = true) }
        }
    }
}
