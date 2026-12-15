package cl.topingames.topinmuscle.presentation.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.topingames.topinmuscle.domain.model.CompletedSet
import cl.topingames.topinmuscle.domain.model.Exercise
import cl.topingames.topinmuscle.domain.model.SetType
import cl.topingames.topinmuscle.domain.model.WorkoutSession
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDay by remember { mutableStateOf<LocalDate?>(null) }
    var toDelete by remember { mutableStateOf<WorkoutSession?>(null) }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Eliminar este entreno?") },
            text = { Text("${s.routineName}. Se quita del historial y de tu racha.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteSession(s.id); toDelete = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        }
    ) { padding ->
        if (state.sessions.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("📋", style = MaterialTheme.typography.displayMedium)
                    Text("Sin entrenos aún", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Completa tu primera rutina", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            return@Scaffold
        }

        val shown = selectedDay?.let { d -> state.sessions.filter { sessionDay(it) == d } } ?: state.sessions
        val monthCount = state.trainedDays.count { YearMonth.from(it) == YearMonth.now() }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryTile("🔥", "${state.streak}", "Racha (días)", Modifier.weight(1f))
                    SummaryTile("🏆", "${state.bestStreak}", "Mejor racha", Modifier.weight(1f))
                    SummaryTile("📅", "$monthCount", "Días este mes", Modifier.weight(1f))
                }
            }
            item {
                CalendarCard(
                    month = month,
                    trainedDays = state.trainedDays,
                    selected = selectedDay,
                    onPrev = { month = month.minusMonths(1) },
                    onNext = { month = month.plusMonths(1) },
                    onDayClick = { d -> selectedDay = if (selectedDay == d) null else d },
                )
            }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        if (selectedDay != null) "Entrenos del ${selectedDay!!.dayOfMonth}/${selectedDay!!.monthValue}" else "Todos los entrenos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (selectedDay != null) TextButton(onClick = { selectedDay = null }) { Text("Ver todos") }
                }
            }
            items(shown, key = { it.id }) { session ->
                SessionCard(session, viewModel::exercise, onDelete = { toDelete = session })
            }
        }
    }
}

@Composable
private fun SummaryTile(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text("$emoji $value", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CalendarCard(
    month: YearMonth,
    trainedDays: Set<LocalDate>,
    selected: LocalDate?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
) {
    val monthNames = listOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre")
    val today = LocalDate.now()
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft, "Mes anterior") }
                Text("${monthNames[month.monthValue - 1]} ${month.year}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, "Mes siguiente") }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val offset = month.atDay(1).dayOfWeek.value - 1   // lunes = 0
            val cells = offset + month.lengthOfMonth()
            val rows = (cells + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val dayNum = r * 7 + c - offset + 1
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                            if (dayNum in 1..month.lengthOfMonth()) {
                                val date = month.atDay(dayNum)
                                val trained = date in trainedDays
                                val isSel = date == selected
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(if (trained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                        .then(
                                            if (isSel) Modifier.border(2.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
                                            else if (date == today) Modifier.border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                                            else Modifier
                                        )
                                        .clickable(enabled = trained) { onDayClick(date) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "$dayNum",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (trained) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (trained) FontWeight.Bold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionCard(session: WorkoutSession, exerciseOf: (String) -> Exercise?, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("EEE dd MMM, HH:mm", Locale("es", "ES"))
    val date = dateFormat.format(Date(session.startTimeMs))
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = { expanded = !expanded },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(session.routineName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                StatChip(Icons.Default.Timer, "${session.durationMinutes} min")
                StatChip(Icons.Default.FitnessCenter, "${session.exercises.size} ejercicios · ${session.totalSets} series")
                if (session.totalVolume > 0) StatChip(Icons.Default.BarChart, "${session.totalVolume.toInt()} kg")
            }

            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                session.exercises.forEach { ce ->
                    val ex = exerciseOf(ce.exerciseId)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(ce.exerciseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        ce.sets.forEach { set ->
                            Text(
                                "Serie ${set.setNumber}: ${formatSet(set, ex)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Eliminar este entreno")
                }
            }
        }
    }
}

private fun formatSet(set: CompletedSet, ex: Exercise?): String {
    val levels = listOf("suave", "media", "fuerte")
    return when {
        set.type == SetType.TABATA -> "${set.repsCompleted} s (Tabata)"
        ex?.isTimed == true -> "${set.repsCompleted} s"
        ex?.usesWeight == true && set.weightKg > 0 -> "${set.repsCompleted} reps · ${fmt(set.weightKg)} kg"
        ex?.usesBand == true && set.weightKg in 1f..3f -> "${set.repsCompleted} reps · banda ${levels[set.weightKg.toInt() - 1]}"
        else -> "${set.repsCompleted} reps"
    }
}

private fun fmt(kg: Float) = if (kg % 1f == 0f) kg.toInt().toString() else kg.toString()

@Composable
fun StatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
