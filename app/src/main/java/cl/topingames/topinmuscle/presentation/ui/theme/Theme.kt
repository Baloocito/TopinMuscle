package cl.topingames.topinmuscle.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// TopinMuscle color palette — dark-first, electric blue + purple accent
private val ElectricBlue = Color(0xFF2979FF)
private val DarkBg = Color(0xFF0D0D0D)
private val Surface = Color(0xFF1A1A2E)
private val SurfaceVariant = Color(0xFF16213E)
private val Accent = Color(0xFFE040FB)
private val OnSurface = Color(0xFFF0F0F0)
private val OnSurfaceMuted = Color(0xFF9E9E9E)
private val Success = Color(0xFF00E676)
private val Error = Color(0xFFFF5252)

private val TopinDarkColors = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A3A6E),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Accent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A1060),
    onSecondaryContainer = Color(0xFFF3DAFF),
    background = DarkBg,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,
    outline = Color(0xFF3A3A5C),
    error = Error,
    onError = Color.White,
    tertiary = Success,
    onTertiary = Color(0xFF003314),
)

@Composable
fun TopinMuscleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TopinDarkColors,
        typography = TopinTypography,
        content = content
    )
}
