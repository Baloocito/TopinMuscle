package cl.topingames.topinmuscle.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import cl.topingames.topinmuscle.domain.model.*
import cl.topingames.topinmuscle.presentation.navigation.sessionRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.showGenerateSheet) {
        GenerateRoutineSheet(
            state = state,
            onDismiss = viewModel::hideGenerateSheet,
            onSetSpace = viewModel::setSpace,
            onSetGoal = viewModel::setGoal,
            onSetMinutes = viewModel::setMinutes,
            onToggleEquipment = viewModel::toggleEquipment,
            onToggleMuscle = viewModel::toggleMuscle,
            onToggleCluster = viewModel::toggleCluster,
            onGenerate = viewModel::generateRoutine,
            onSave = viewModel::saveGeneratedRoutine,
            onStart = {
                viewModel.saveAndStart { id ->
                    navController.navigate(sessionRoute(id))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "TopinMuscle 💪",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            if (state.userName.isNotBlank()) "¡A entrenar, ${state.userName}!" else "¡A entrenar!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::showGenerateSheet,
                icon = { Icon(Icons.Default.AutoAwesome, null) },
                text = { Text("Generar rutina") },
                containerColor = MaterialTheme.colorScheme.primary,
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Stats row
            item {
                StatsRow(
                    totalWorkouts = state.totalWorkouts,
                    streak = state.currentStreak,
                    totalMinutes = state.totalMinutes,
                )
            }

            // Recent routines
            if (state.recentRoutines.isNotEmpty()) {
                item {
                    Text(
                        "Rutinas recientes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.recentRoutines) { routine ->
                            RoutineCard(
                                routine = routine,
                                onClick = {
                                    navController.navigate(sessionRoute(routine.id))
                                },
                            )
                        }
                    }
                }
            } else {
                item {
                    EmptyRoutinesCard(onGenerate = viewModel::showGenerateSheet)
                }
            }

            // Spacer para FAB
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
fun StatsRow(totalWorkouts: Int, streak: Int, totalMinutes: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            value = "$totalWorkouts",
            label = "Entrenos",
            icon = Icons.Default.FitnessCenter,
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = "$streak🔥",
            label = "Racha días",
            icon = Icons.Default.LocalFireDepartment,
        )
        StatCard(
            modifier = Modifier.weight(1f),
            value = "${totalMinutes / 60}h",
            label = "Total horas",
            icon = Icons.Default.Timer,
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun RoutineCard(routine: Routine, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(200.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(routine.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Timer, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${routine.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                routine.exercises.size.let { "$it ejercicios" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun EmptyRoutinesCard(onGenerate: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("🏋️", style = MaterialTheme.typography.displaySmall)
            Text(
                "Aún no tienes rutinas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Genera tu primera rutina personalizada según tu espacio y equipo disponible.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onGenerate) {
                Icon(Icons.Default.AutoAwesome, null)
                Spacer(Modifier.width(8.dp))
                Text("Generar rutina")
            }
        }
    }
}
