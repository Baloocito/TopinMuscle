package cl.topingames.topinmuscle.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.topingames.topinmuscle.presentation.ui.history.HistoryScreen
import cl.topingames.topinmuscle.presentation.ui.home.HomeScreen
import cl.topingames.topinmuscle.presentation.ui.routines.RoutineEditScreen
import cl.topingames.topinmuscle.presentation.ui.routines.RoutinesScreen
import cl.topingames.topinmuscle.presentation.ui.settings.SettingsScreen
import cl.topingames.topinmuscle.presentation.ui.workout.WorkoutScreen

/** El entreno en curso es una pantalla aparte (sin barra inferior), no una pestaña. */
const val SESSION_ROUTE = "session"
fun sessionRoute(routineId: String) = "$SESSION_ROUTE/$routineId"

const val EDIT_ROUTE = "edit"
fun editRoute(routineId: String) = "$EDIT_ROUTE/$routineId"

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Workout : Screen("workout", "Entrena", Icons.Default.FitnessCenter)
    object History : Screen("history", "Historial", Icons.Default.History)
    object Settings : Screen("settings", "Perfil", Icons.Default.Person)
}

val bottomNavScreens = listOf(Screen.Home, Screen.Workout, Screen.History, Screen.Settings)

@Composable
fun TopinMuscleNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val inSession = currentDestination?.route?.let { it.startsWith(SESSION_ROUTE) || it.startsWith(EDIT_ROUTE) } == true

    Scaffold(
        bottomBar = {
            if (!inSession) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    bottomNavScreens.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label, style = MaterialTheme.typography.labelMedium) },
                            selected = selected,
                            onClick = {
                                if (screen == Screen.Home) {
                                    // Volver a Inicio siempre: si ya está en la pila, sacamos todo lo de encima.
                                    if (!navController.popBackStack(Screen.Home.route, false)) {
                                        navController.navigate(Screen.Home.route) { launchSingleTop = true }
                                    }
                                } else {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Workout.route) { RoutinesScreen(navController) }
            composable(
                route = "$SESSION_ROUTE/{routineId}",
                arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
            ) { WorkoutScreen(navController) }
            composable(
                route = "$EDIT_ROUTE/{routineId}",
                arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
            ) { RoutineEditScreen(navController) }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
