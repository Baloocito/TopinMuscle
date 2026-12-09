package cl.topingames.topinmuscle.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.topingames.topinmuscle.data.repository.ProfileRepository
import cl.topingames.topinmuscle.domain.model.UserProfile
import cl.topingames.topinmuscle.domain.model.WorkoutGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val name: String = "",
    val weight: String = "",
    val height: String = "",
    val goal: WorkoutGoal = WorkoutGoal.HYPERTROPHY,
    val saved: Boolean = false,
    val loaded: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepo: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val p = profileRepo.profile.first()
            _uiState.value = SettingsUiState(
                name = p.name,
                weight = p.weightKg?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: "",
                height = p.heightCm?.toString() ?: "",
                goal = p.goal,
                loaded = true,
            )
        }
    }

    fun setName(v: String) = _uiState.update { it.copy(name = v, saved = false) }
    fun setWeight(v: String) = _uiState.update { it.copy(weight = v.filter { c -> c.isDigit() || c == '.' }, saved = false) }
    fun setHeight(v: String) = _uiState.update { it.copy(height = v.filter { c -> c.isDigit() }, saved = false) }
    fun setGoal(g: WorkoutGoal) = _uiState.update { it.copy(goal = g, saved = false) }

    fun save() {
        val s = _uiState.value
        viewModelScope.launch {
            profileRepo.save(
                UserProfile(
                    name = s.name.trim(),
                    weightKg = s.weight.toFloatOrNull(),
                    heightCm = s.height.toIntOrNull(),
                    goal = s.goal,
                )
            )
            _uiState.update { it.copy(saved = true) }
        }
    }
}
