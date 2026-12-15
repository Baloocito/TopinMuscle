package cl.topingames.topinmuscle.presentation.ui.workout

import androidx.compose.animation.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import cl.topingames.topinmuscle.presentation.navigation.Screen
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import cl.topingames.topinmuscle.domain.model.ActiveExercise
import cl.topingames.topinmuscle.domain.model.ActiveSet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    navController: NavController,
    viewModel: WorkoutViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    val tabata by viewModel.tabataEnabled.collectAsStateWithLifecycle()
    var autoRun by rememberSaveable { mutableStateOf(false) }

    var confirmExit by remember { mutableStateOf(false) }
    BackHandler(enabled = state.activeWorkout != null && !state.isFinished) { confirmExit = true }
    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("¿Salir del entreno?") },
            text = { Text("Se perderá el progreso de esta sesión. Si ya terminaste, usa \"Terminar\" para guardarlo.") },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; navController.popBackStack() }) { Text("Salir sin guardar") }
            },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Seguir") } },
        )
    }

    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        state.isFinished -> {
            WorkoutFinishedScreen(
                routine = state.routine,
                saved = state.savedSession,
                onHistory = { navController.navigate(Screen.History.route) { popUpTo(Screen.Home.route) } },
                onHome = { navController.popBackStack(Screen.Home.route, false) },
            )
        }
        state.errorMessage != null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.errorMessage ?: "", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { navController.popBackStack() }) { Text("Volver") }
                }
            }
        }
        state.activeWorkout == null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        else -> {
            val workout = state.activeWorkout ?: return
            val currentExercise = workout.exercises.getOrNull(workout.currentExerciseIndex)

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(workout.routine.name, maxLines = 1) },
                        navigationIcon = {
                            IconButton(onClick = { confirmExit = true }) {
                                Icon(Icons.Default.Close, null)
                            }
                        },
                        actions = {
                            Text(
                                "${workout.currentExerciseIndex + 1}/${workout.exercises.size}",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(end = 16.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Progress
                    LinearProgressIndicator(
                        progress = {
                            (workout.currentExerciseIndex.toFloat() / workout.exercises.size)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Rest timer overlay
                    AnimatedVisibility(
                        visible = state.isResting,
                        enter = slideInVertically() + fadeIn(),
                        exit = slideOutVertically() + fadeOut(),
                    ) {
                        RestTimerCard(
                            secondsRemaining = state.restTimerSeconds,
                            onSkip = viewModel::skipRest,
                        )
                    }

                    // Current exercise
                    if (currentExercise != null) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            key(currentExercise.exercise.id) {
                                ExerciseCard(
                                    exercise = currentExercise,
                                    exerciseIndex = workout.currentExerciseIndex,
                                    hint = state.hints[currentExercise.exercise.id],
                                    onCompleteSet = { e, i, r, w -> viewModel.completeSet(e, i, r, w) },
                                    onTabataSet = { e, i, secs ->
                                        viewModel.completeSet(e, i, secs, 0f, startRest = false, type = cl.topingames.topinmuscle.domain.model.SetType.TABATA)
                                    },
                                    tabata = tabata,
                                    onToggleTabata = {
                                        autoRun = false
                                        viewModel.setTabata(!tabata)
                                    },
                                    autoRun = autoRun,
                                    onAutoRunChange = { autoRun = it },
                                    nextExerciseName = workout.exercises.getOrNull(workout.currentExerciseIndex + 1)?.exercise?.name,
                                    onExerciseFinished = viewModel::nextExercise,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = viewModel::finishWorkout,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Terminar", maxLines = 1)
                            }
                            Button(
                                onClick = viewModel::nextExercise,
                                modifier = Modifier.weight(2f),
                            ) {
                                Icon(Icons.Default.SkipNext, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (workout.currentExerciseIndex + 1 < workout.exercises.size)
                                        "Siguiente ejercicio" else "Finalizar entreno"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RestTimerCard(secondsRemaining: Int, onSkip: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    "Descanso",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    "${secondsRemaining}s",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            TextButton(onClick = onSkip) {
                Text("Saltar", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
fun ExerciseCard(
    exercise: ActiveExercise,
    exerciseIndex: Int,
    hint: ExerciseHint?,
    onCompleteSet: (Int, Int, Int, Float) -> Unit,
    onTabataSet: (Int, Int, Int) -> Unit,
    tabata: Boolean,
    onToggleTabata: () -> Unit,
    autoRun: Boolean,
    onAutoRunChange: (Boolean) -> Unit,
    nextExerciseName: String?,
    onExerciseFinished: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Header
            Text(
                exercise.exercise.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
            )
            if (exercise.exercise.techniqueNotes.isNotEmpty()) {
                Text(
                    "💡 ${exercise.exercise.techniqueNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (hint != null) {
                Text(
                    "📈 Última vez: ${hint.last}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (hint.suggestion != null) {
                    Text(
                        "🎯 ${hint.suggestion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
            var showSteps by remember(exercise.exercise.id) { mutableStateOf(false) }
            var showVideoInfo by remember(exercise.exercise.id) { mutableStateOf(false) }
            if (showVideoInfo) {
                AlertDialog(
                    onDismissRequest = { showVideoInfo = false },
                    title = { Text("Abrir YouTube") },
                    text = { Text("Se abrirá YouTube con una búsqueda de \"${exercise.exercise.name}\". Necesitas conexión a internet.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showVideoInfo = false
                            val q = java.net.URLEncoder.encode("como hacer ${exercise.exercise.name} ejercicio", "UTF-8")
                            uriHandler.openUri("https://www.youtube.com/results?search_query=$q")
                        }) { Text("Abrir") }
                    },
                    dismissButton = { TextButton(onClick = { showVideoInfo = false }) { Text("Cancelar") } },
                )
            }
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 36.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (exercise.exercise.steps.isNotEmpty()) {
                    TextButton(onClick = { showSteps = !showSteps }, contentPadding = PaddingValues(0.dp)) {
                        Text(if (showSteps) "▲ Ocultar pasos" else "▼ Cómo se hace")
                    }
                }
                TextButton(
                    onClick = { showVideoInfo = true },
                    contentPadding = PaddingValues(0.dp),
                ) { Text("▶ Ver video") }
            }
            }
            if (showSteps) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    exercise.exercise.steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            HorizontalDivider()

            // Muscle tags
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                exercise.exercise.primaryMuscles.take(3).forEach { muscle ->
                    SuggestionChip(
                        onClick = {},
                        label = { Text(muscle.displayName, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            FilterChip(
                selected = tabata,
                onClick = onToggleTabata,
                label = { Text("⏱ Modo Tabata (con todo)") },
            )

            if (tabata) {
                TabataPanel(exercise, exerciseIndex, onTabataSet, autoRun, onAutoRunChange, nextExerciseName, onExerciseFinished)
            } else
            // Sets
            exercise.sets.forEachIndexed { setIdx, set ->
                SetRow(
                    set = set,
                    targetReps = exercise.targetReps,
                    isTimed = exercise.exercise.isTimed,
                    usesWeight = exercise.exercise.usesWeight,
                    usesBand = exercise.exercise.usesBand,
                    onComplete = { reps, weight ->
                        onCompleteSet(exerciseIndex, setIdx, reps, weight)
                    },
                )
            }
        }
    }
}

@Composable
fun SetRow(set: ActiveSet, targetReps: Int, isTimed: Boolean = false, usesWeight: Boolean = false, usesBand: Boolean = false, onComplete: (Int, Float) -> Unit) {
    var reps by remember(set.setNumber) { mutableStateOf(set.repsCompleted.toString()) }
    var weight by remember(set.setNumber) { mutableStateOf(if (set.weightKg > 0) set.weightKg.toString() else "") }
    var bandLevel by remember(set.setNumber) { mutableStateOf(if (set.weightKg in 1f..3f) set.weightKg.toInt() else 2) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Set number badge
        Surface(
            shape = MaterialTheme.shapes.small,
            color = if (set.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (set.completed) {
                    Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("${set.setNumber}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Reps field
        OutlinedTextField(
            value = reps,
            onValueChange = { reps = it.filter { c -> c.isDigit() } },
            label = { Text(if (isTimed) "Seg" else "Reps") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            enabled = !set.completed,
        )

        if (usesWeight) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("kg") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = !set.completed,
            )
        }

        if (usesBand) {
            AssistChip(
                onClick = { if (!set.completed) bandLevel = bandLevel % 3 + 1 },
                label = { Text(listOf("Suave", "Media", "Fuerte")[bandLevel - 1], maxLines = 1) },
                modifier = Modifier.weight(1.2f),
            )
        }

        // Complete button
        if (!set.completed) {
            IconButton(
                onClick = {
                    onComplete(reps.toIntOrNull() ?: targetReps, if (usesWeight) weight.toFloatOrNull() ?: 0f else if (usesBand) bandLevel.toFloat() else 0f)
                }
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
fun WorkoutFinishedScreen(
    routine: cl.topingames.topinmuscle.domain.model.Routine?,
    saved: Boolean,
    onHistory: () -> Unit,
    onHome: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Text(if (saved) "🎉" else "🤔", style = MaterialTheme.typography.displayLarge)
            Text(
                if (saved) "¡Entreno completado!" else "Sin series completadas",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Text(
                if (saved) routine?.name ?: "Rutina"
                else "No se guardó nada en el historial. Marca cada serie con el check al terminarla.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Generar otro entreno") }
            if (saved) {
                OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) { Text("Ver historial") }
            }
        }
    }
}


private enum class TabataPhase { IDLE, READY, WORK, REST, DONE }

@Composable
private fun TabataPanel(
    exercise: ActiveExercise,
    exerciseIndex: Int,
    onSetDone: (Int, Int, Int) -> Unit,
    autoRun: Boolean,
    onAutoRunChange: (Boolean) -> Unit,
    nextExerciseName: String?,
    onExerciseFinished: () -> Unit,
) {
    var workSecs by rememberSaveable { mutableStateOf(30) }
    var restSecs by rememberSaveable { mutableStateOf(listOf(15, 30, 45, 60, 90).minByOrNull { kotlin.math.abs(it - exercise.restSeconds) } ?: 45) }
    val allDone = exercise.sets.all { it.completed }
    var phase by remember { mutableStateOf(if (allDone) TabataPhase.DONE else TabataPhase.IDLE) }
    var remaining by remember { mutableStateOf(0) }
    var currentSet by remember { mutableStateOf(exercise.sets.indexOfFirst { !it.completed }.coerceAtLeast(0)) }
    val startedByAuto = remember { autoRun && !allDone }
    var running by remember { mutableStateOf(startedByAuto) }
    val doneCb by rememberUpdatedState(onSetDone)
    val finishedCb by rememberUpdatedState(onExerciseFinished)

    val tone = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }
    DisposableEffect(Unit) { onDispose { tone.release() } }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val total = exercise.sets.size
        suspend fun countdown(p: TabataPhase, secs: Int) {
            phase = p
            remaining = secs
            while (remaining > 0) {
                if (remaining <= 3) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                delay(1000)
                remaining--
            }
        }
        countdown(TabataPhase.READY, if (startedByAuto) 3 else 5)
        while (currentSet < total) {
            tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
            countdown(TabataPhase.WORK, workSecs)
            tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
            doneCb(exerciseIndex, currentSet, workSecs)
            currentSet++
            if (currentSet < total) countdown(TabataPhase.REST, restSecs)
        }
        tone.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 1000)
        if (nextExerciseName != null) countdown(TabataPhase.REST, restSecs)
        phase = TabataPhase.DONE
        running = false
        onAutoRunChange(nextExerciseName != null)
        finishedCb()   // pasa solo al siguiente (o termina el entreno)
    }

    val color = when (phase) {
        TabataPhase.WORK -> MaterialTheme.colorScheme.primary
        TabataPhase.REST -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val resting = phase == TabataPhase.REST
    val afterLastSet = resting && currentSet >= exercise.sets.size
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            when (phase) {
                TabataPhase.IDLE -> "Serie ${currentSet + 1} de ${exercise.sets.size}"
                TabataPhase.READY -> "¡PREPÁRATE!"
                TabataPhase.WORK -> "¡TRABAJA! · serie ${currentSet + 1} de ${exercise.sets.size}"
                TabataPhase.REST ->
                    if (afterLastSet) "DESCANSA · sigue: ${nextExerciseName ?: ""}"
                    else "DESCANSA · sigue la serie ${currentSet + 1}"
                TabataPhase.DONE -> "¡Ejercicio listo!"
            },
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
        if (phase != TabataPhase.IDLE && phase != TabataPhase.DONE) {
            Text("$remaining", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black, color = color)
        }
        if (phase == TabataPhase.IDLE) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { workSecs = when (workSecs) { 20 -> 30; 30 -> 40; 40 -> 45; else -> 20 } },
                    label = { Text("Trabajo ${workSecs}s", maxLines = 1) },
                )
                AssistChip(
                    onClick = { restSecs = when (restSecs) { 15 -> 30; 30 -> 45; 45 -> 60; 60 -> 90; else -> 15 } },
                    label = { Text("Descanso ${restSecs}s", maxLines = 1) },
                )
            }
            Text(
                "Toca los tiempos para cambiarlos. Haz todas las repeticiones que puedas; suena un pitido en los últimos 3 segundos. Al terminar pasa solo al siguiente ejercicio.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (phase != TabataPhase.DONE) {
            Button(
                onClick = {
                    if (running) {
                        running = false
                        phase = TabataPhase.IDLE
                        onAutoRunChange(false)
                    } else {
                        onAutoRunChange(true)
                        running = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (running) "Detener" else if (currentSet > 0) "Continuar" else "Empezar") }
        }
    }
}
