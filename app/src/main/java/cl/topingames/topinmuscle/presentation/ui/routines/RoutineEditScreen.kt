package cl.topingames.topinmuscle.presentation.ui.routines

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import cl.topingames.topinmuscle.domain.model.Equipment
import cl.topingames.topinmuscle.domain.model.Exercise
import cl.topingames.topinmuscle.domain.model.MuscleGroup

private val equipmentLabel = mapOf(
    Equipment.NONE to "Solo cuerpo", Equipment.CHAIR to "Silla", Equipment.WALL to "Pared",
    Equipment.DUMBBELLS to "Mancuernas", Equipment.RESISTANCE_BAND to "Bandas", Equipment.BARBELL to "Barra",
    Equipment.BENCH to "Banco", Equipment.GRIPPERS to "Pinzas", Equipment.TABLE to "Mesa", Equipment.TOWEL to "Toalla",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditScreen(
    navController: NavController,
    viewModel: RoutineEditViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var picker by remember { mutableStateOf<PickerTarget?>(null) }

    LaunchedEffect(state.saved) { if (state.saved) navController.popBackStack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar rutina", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.Close, "Cancelar") }
                },
                actions = {
                    TextButton(onClick = viewModel::save, enabled = !state.isEmpty) { Text("Guardar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        }
    ) { padding ->
        when {
            !state.loaded -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.notFound -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rutina no encontrada")
                    Button(onClick = { navController.popBackStack() }) { Text("Volver") }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = viewModel::setName,
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text(
                        "${state.items.size} ejercicios · ${viewModel.estimatedMinutes(state.items)} min aprox.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                itemsIndexed(state.items, key = { i, re -> "${re.exerciseId}-$i" }) { index, re ->
                    val ex = viewModel.exercise(re.exerciseId)
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${index + 1}. ${ex?.name ?: re.exerciseId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        ex?.primaryMuscles?.joinToString { it.displayName } ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { viewModel.move(index, -1) }, enabled = index > 0) { Icon(Icons.Default.KeyboardArrowUp, "Subir") }
                                IconButton(onClick = { viewModel.move(index, 1) }, enabled = index < state.items.lastIndex) { Icon(Icons.Default.KeyboardArrowDown, "Bajar") }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Stepper("Series", re.sets, onMinus = { viewModel.changeSets(index, -1) }, onPlus = { viewModel.changeSets(index, 1) }, Modifier.weight(1f))
                                Stepper(
                                    if (ex?.isTimed == true) "Segundos" else "Reps", re.reps,
                                    onMinus = { viewModel.changeReps(index, if (ex?.isTimed == true) -5 else -1) },
                                    onPlus = { viewModel.changeReps(index, if (ex?.isTimed == true) 5 else 1) },
                                    Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { picker = PickerTarget.Replace(index, ex) }, Modifier.weight(1f)) {
                                    Icon(Icons.Default.SwapHoriz, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Cambiar", maxLines = 1)
                                }
                                OutlinedButton(onClick = { viewModel.remove(index) }, Modifier.weight(1f)) {
                                    Icon(Icons.Default.Delete, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Quitar", maxLines = 1)
                                }
                            }
                        }
                    }
                }
                item {
                    Button(onClick = { picker = PickerTarget.Add }, Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Agregar ejercicio")
                    }
                }
                if (state.isEmpty) item {
                    Text("Agrega al menos un ejercicio para poder guardar.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    picker?.let { target ->
        ExercisePicker(
            viewModel = viewModel,
            initialMuscle = (target as? PickerTarget.Replace)?.current?.primaryMuscles?.firstOrNull(),
            onDismiss = { picker = null },
            onPick = { ex ->
                when (target) {
                    is PickerTarget.Replace -> viewModel.replace(target.index, ex.id)
                    PickerTarget.Add -> viewModel.add(ex.id)
                }
                picker = null
            },
        )
    }
}

private sealed interface PickerTarget {
    data class Replace(val index: Int, val current: Exercise?) : PickerTarget
    data object Add : PickerTarget
}

@Composable
private fun Stepper(label: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus) { Icon(Icons.Default.Remove, "Menos") }
            Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = onPlus) { Icon(Icons.Default.Add, "Más") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExercisePicker(
    viewModel: RoutineEditViewModel,
    initialMuscle: MuscleGroup?,
    onDismiss: () -> Unit,
    onPick: (Exercise) -> Unit,
) {
    val routine = viewModel.routine
    var muscle by remember { mutableStateOf(initialMuscle) }
    var onlyMyGear by remember { mutableStateOf(true) }
    val all = viewModel.exerciseRepo.all
    val list = all.filter { ex ->
        (muscle == null || muscle in ex.primaryMuscles) &&
            (!onlyMyGear || routine == null || (
                ex.spaceRequired.ordinal <= routine.spaceRequired.ordinal &&
                    ex.equipment.all { it == Equipment.NONE || it in routine.equipment }))
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Elige un ejercicio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FilterChip(
                selected = onlyMyGear,
                onClick = { onlyMyGear = !onlyMyGear },
                label = { Text("Solo con el equipo de esta rutina") },
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item { FilterChip(selected = muscle == null, onClick = { muscle = null }, label = { Text("Todos") }) }
                items(MuscleGroup.entries.toList()) { m ->
                    FilterChip(selected = muscle == m, onClick = { muscle = if (muscle == m) null else m }, label = { Text(m.displayName) })
                }
            }
            if (list.isEmpty()) {
                Text("No hay ejercicios con ese filtro. Prueba quitando «Solo con el equipo…».", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(list, key = { it.id }) { ex ->
                    Column(Modifier.fillMaxWidth().clickable { onPick(ex) }.padding(vertical = 10.dp)) {
                        Text(ex.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            ex.primaryMuscles.joinToString { it.displayName } + " · " +
                                ex.equipment.joinToString { equipmentLabel[it] ?: "" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider()
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
