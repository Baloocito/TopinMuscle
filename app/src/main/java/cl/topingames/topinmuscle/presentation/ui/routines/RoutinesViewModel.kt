package cl.topingames.topinmuscle.presentation.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.RoutineRepository
import cl.topingames.topinmuscle.domain.model.Routine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoutinesViewModel @Inject constructor(
    private val routineRepo: RoutineRepository,
) : ViewModel() {

    val routines: StateFlow<List<Routine>> = routineRepo.getAllRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(routine: Routine) {
        viewModelScope.launch { routineRepo.deleteRoutine(routine) }
    }
}
