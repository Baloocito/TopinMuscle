package cl.topingames.topinmuscle.presentation.ui.workout

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import cl.topingames.topinmuscle.presentation.navigation.Screen
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        state.isFinished -> {
            WorkoutFinishedScreen(
                routine = state.routine,
                onBack = { navController.navigate(Screen.History.route) { popUpTo(Screen.Home.route) } },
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
            RoutinePicker(
                routines = state.routines,
                onSelect = { navController.navigate("${Screen.Workout.route}?routineId=${it.id}") },
                onDelete = viewModel::deleteRoutine,
                onGoHome = { navController.navigate(Screen.Home.route) },
            )
        }
        else -> {
            val workout = state.activeWorkout ?: return
            val currentExercise = workout.exercises.getOrNull(workout.currentExerciseIndex)

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(workout.routine.name, maxLines = 1) },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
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
                        ExerciseCard(
                            exercise = currentExercise,
                            exerciseIndex = workout.currentExerciseIndex,
                            onCompleteSet = viewModel::completeSet,
                        )

                        Spacer(Modifier.weight(1f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = viewModel::finishWorkout,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Flag, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Terminar")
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
    onCompleteSet: (Int, Int, Int, Float) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

            // Sets
            exercise.sets.forEachIndexed { setIdx, set ->
                SetRow(
                    set = set,
                    targetReps = exercise.targetReps,
                    isTimed = exercise.exercise.isTimed,
                    onComplete = { reps, weight ->
                        onCompleteSet(exerciseIndex, setIdx, reps, weight)
                    },
                )
            }
        }
    }
}

@Composable
fun SetRow(set: ActiveSet, targetReps: Int, isTimed: Boolean = false, onComplete: (Int, Float) -> Unit) {
    var reps by remember(set.setNumber) { mutableStateOf(set.repsCompleted.toString()) }
    var weight by remember(set.setNumber) { mutableStateOf(if (set.weightKg > 0) set.weightKg.toString() else "") }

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

        // Weight field (no aplica a ejercicios por tiempo)
        if (!isTimed) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("kg") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = !set.completed,
            )
        }

        // Complete button
        if (!set.completed) {
            IconButton(
                onClick = {
                    onComplete(reps.toIntOrNull() ?: targetReps, weight.toFloatOrNull() ?: 0f)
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
    onBack: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Text("🎉", style = MaterialTheme.typography.displayLarge)
            Text(
                "¡Entreno completado!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
            )
            Text(
                routine?.name ?: "Rutina",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Ver historial")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinePicker(
    routines: List<cl.topingames.topinmuscle.domain.model.Routine>,
    onSelect: (cl.topingames.topinmuscle.domain.model.Routine) -> Unit,
    onDelete: (cl.topingames.topinmuscle.domain.model.Routine) -> Unit,
    onGoHome: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Elige tu rutina", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        }
    ) { padding ->
        if (routines.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(32.dp),
                ) {
                    Text("🏋️", style = MaterialTheme.typography.displayMedium)
                    Text("Aún no tienes rutinas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Genera una desde Inicio y aparecerá aquí.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onGoHome) { Text("Ir a Inicio") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(routines, key = { it.id }) { routine ->
                    Card(
                        onClick = { onSelect(routine) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${routine.exercises.size} ejercicios · ${routine.estimatedMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onDelete(routine) }) {
                                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
