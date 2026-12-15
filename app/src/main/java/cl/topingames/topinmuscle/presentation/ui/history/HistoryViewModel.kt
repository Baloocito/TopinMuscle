package cl.topingames.topinmuscle.presentation.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.ExerciseRepository
import cl.topingames.topinmuscle.data.repository.WorkoutSessionRepository
import cl.topingames.topinmuscle.domain.model.Exercise
import cl.topingames.topinmuscle.domain.model.WorkoutSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class HistoryUiState(
    val sessions: List<WorkoutSession> = emptyList(),
    val trainedDays: Set<LocalDate> = emptySet(),
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val isLoading: Boolean = true,
)

fun sessionDay(session: WorkoutSession): LocalDate =
    Instant.ofEpochMilli(session.startTimeMs).atZone(ZoneId.systemDefault()).toLocalDate()

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val sessionRepo: WorkoutSessionRepository,
    private val exerciseRepo: ExerciseRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = sessionRepo.getAllSessions()
        .map { sessions ->
            val days = sessions.map { sessionDay(it) }.toSet()
            HistoryUiState(
                sessions = sessions,
                trainedDays = days,
                streak = currentStreak(days),
                bestStreak = bestStreak(days),
                isLoading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState(),
        )

    fun exercise(id: String): Exercise? = exerciseRepo.findById(id)

    fun deleteSession(id: String) {
        viewModelScope.launch { sessionRepo.deleteSession(id) }
    }

    private fun currentStreak(days: Set<LocalDate>): Int {
        var day = LocalDate.now()
        if (day !in days) day = day.minusDays(1)
        var n = 0
        while (day in days) { n++; day = day.minusDays(1) }
        return n
    }

    private fun bestStreak(days: Set<LocalDate>): Int {
        var best = 0
        for (d in days) {
            if (d.minusDays(1) in days) continue   // solo contamos desde el inicio de cada racha
            var n = 0
            var x = d
            while (x in days) { n++; x = x.plusDays(1) }
            if (n > best) best = n
        }
        return best
    }
}
