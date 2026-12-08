package cl.topingames.topinmuscle.presentation.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.WorkoutSessionRepository
import cl.topingames.topinmuscle.domain.model.WorkoutSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HistoryUiState(
    val sessions: List<WorkoutSession> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sessionRepo: WorkoutSessionRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = sessionRepo.getAllSessions()
        .map { sessions -> HistoryUiState(sessions = sessions, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState(),
        )
}
