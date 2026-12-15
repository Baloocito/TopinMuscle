package cl.topingames.topinmuscle.tabata

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class TabataPhase { IDLE, READY, WORK, REST }

data class TabataState(
    val running: Boolean = false,
    val phase: TabataPhase = TabataPhase.IDLE,
    val remaining: Int = 0,
    val exerciseIndex: Int = -1,
    val setIndex: Int = 0,
    val totalSets: Int = 0,
    val exerciseName: String = "",
    val nextName: String? = null,
)

/** Tiempos elegidos (se mantienen entre ejercicios). */
data class TabataConfig(val workSecs: Int = 30, val restSecs: Int = 45)

/**
 * Estado compartido del Tabata: lo escribe el WorkoutViewModel, lo leen la pantalla,
 * la notificación (servicio) y la ventana en miniatura.
 */
@Singleton
class TabataStateHolder @Inject constructor() {
    private val _state = MutableStateFlow(TabataState())
    val state: StateFlow<TabataState> = _state.asStateFlow()

    private val _config = MutableStateFlow(TabataConfig())
    val config: StateFlow<TabataConfig> = _config.asStateFlow()

    private val _inPip = MutableStateFlow(false)
    val inPip: StateFlow<Boolean> = _inPip.asStateFlow()

    /** Pedidos de detener desde la notificación. */
    val stopRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun set(state: TabataState) { _state.value = state }
    fun reset() { _state.value = TabataState() }
    fun setConfig(config: TabataConfig) { _config.value = config }
    fun setInPip(value: Boolean) { _inPip.value = value }
}
