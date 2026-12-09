package cl.topingames.topinmuscle.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import cl.topingames.topinmuscle.domain.model.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GenerateRoutineSheet(
    state: HomeUiState,
    onDismiss: () -> Unit,
    onSetSpace: (Space) -> Unit,
    onSetGoal: (WorkoutGoal) -> Unit,
    onSetMinutes: (Int) -> Unit,
    onToggleEquipment: (Equipment) -> Unit,
    onToggleMuscle: (MuscleGroup) -> Unit,
    onToggleCluster: (MuscleCluster) -> Unit,
    onGenerate: () -> Unit,
    onSave: () -> Unit,
    onStart: (Routine) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "Generar rutina 🎯",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
            )

            // Espacio
            SectionLabel("Espacio disponible")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Space.entries.forEach { space ->
                    FilterChip(
                        selected = state.selectedSpace == space,
                        onClick = { onSetSpace(space) },
                        label = {
                            Text(when (space) {
                                Space.SMALL -> "Mínimo"
                                Space.MEDIUM -> "Mediano"
                                Space.LARGE -> "Amplio"
                            })
                        },
                    )
                }
            }

            // Objetivo
            SectionLabel("Objetivo")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                WorkoutGoal.entries.forEach { goal ->
                    FilterChip(
                        modifier = Modifier.weight(1f),
                        selected = state.selectedGoal == goal,
                        onClick = { onSetGoal(goal) },
                        label = {
                            Text(
                                when (goal) {
                                    WorkoutGoal.STRENGTH -> "Fuerza"
                                    WorkoutGoal.HYPERTROPHY -> "Volumen"
                                    WorkoutGoal.ENDURANCE -> "Resistencia"
                                    WorkoutGoal.MOBILITY -> "Movilidad"
                                },
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            // Duración
            SectionLabel("Duración: ${state.selectedMinutes} min")
            Slider(
                value = state.selectedMinutes.toFloat(),
                onValueChange = { onSetMinutes(it.toInt()) },
                valueRange = 15f..90f,
                steps = 4,
            )

            // Equipamiento
            SectionLabel("Equipamiento disponible")
            EquipmentChips(state.selectedEquipment, onToggleEquipment)

            // Músculos objetivo (opcional)
            SectionLabel("Músculos a trabajar (vacío = cuerpo completo)")
            MuscleChips(state.selectedMuscles, onToggleMuscle, onToggleCluster)

            // Resultado generado
            if (state.generatedRoutine != null) {
                val routine = state.generatedRoutine
                HorizontalDivider()
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "✅ Rutina generada",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            routine.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "${routine.exercises.size} ejercicios · ${routine.estimatedMinutes} min\nTrabaja: ${routine.targetMuscles.joinToString { it.displayName }}" +
                                (if (routine.description.isNotBlank()) "\n${routine.description}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.previewLines.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedButton(
                    onClick = onGenerate,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isGenerating,
                ) {
                    Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generar otra distinta")
                }
                Text(
                    "También puedes cambiar músculos, tiempo o equipo arriba y generar de nuevo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSave, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Save, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar")
                    }
                    Button(
                        onClick = { onStart(routine) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("¡Empezar!")
                    }
                }
            } else {
                state.generateError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onGenerate,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isGenerating,
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generar")
                    }
                }
            }
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EquipmentChips(selected: List<Equipment>, onToggle: (Equipment) -> Unit) {
    val equipmentLabels = mapOf(
        Equipment.NONE to "Solo cuerpo",
        Equipment.CHAIR to "Silla",
        Equipment.WALL to "Pared",
        Equipment.DUMBBELLS to "Mancuernas",
        Equipment.RESISTANCE_BAND to "Bandas",
        Equipment.BARBELL to "Barra",
        Equipment.BENCH to "Banco",
        Equipment.GRIPPERS to "Pinzas",
        Equipment.TABLE to "Mesa",
        Equipment.TOWEL to "Toalla",
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Equipment.entries.forEach { eq ->
            FilterChip(
                selected = eq in selected,
                onClick = { onToggle(eq) },
                label = { Text(equipmentLabels[eq] ?: eq.name) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleChips(
    selected: List<MuscleGroup>,
    onToggle: (MuscleGroup) -> Unit,
    onToggleCluster: (MuscleCluster) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MuscleCluster.entries.forEach { c ->
                FilterChip(
                    selected = c.muscles.all { it in selected },
                    onClick = { onToggleCluster(c) },
                    label = { Text(c.displayName, fontWeight = FontWeight.Bold) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MuscleGroup.entries.forEach { muscle ->
                FilterChip(
                    selected = muscle in selected,
                    onClick = { onToggle(muscle) },
                    label = { Text(muscle.displayName) },
                )
            }
        }
    }
}
