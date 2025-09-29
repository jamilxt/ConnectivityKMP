package sample.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/**
 * Theme configuration for the ConnectivityKMP sample app
 */
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color
)

/**
 * Light theme colors
 */
val LightColors = AppColors(
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFF0F0F0),
    onBackground = Color(0xFF1A1A1A),
    onSurface = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFF666666),
    primary = Color(0xFF2196F3),
    secondary = Color(0xFF757575),
    success = Color(0xFF4CAF50),
    warning = Color(0xFFFF9800),
    error = Color(0xFFF44336),
    info = Color(0xFF2196F3)
)

/**
 * Dark theme colors
 */
val DarkColors = AppColors(
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2D2D2D),
    onBackground = Color(0xFFFFFFFF),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFBBBBBB),
    primary = Color(0xFF64B5F6),
    secondary = Color(0xFF9E9E9E),
    success = Color(0xFF66BB6A),
    warning = Color(0xFFFFB74D),
    error = Color(0xFFEF5350),
    info = Color(0xFF64B5F6)
)

/**
 * Theme mode enumeration
 */
enum class ThemeMode {
    Light,
    Dark,
    System
}

/**
 * Theme state management
 */
class ThemeState {
    private val _themeMode = mutableStateOf(ThemeMode.System)
    val themeMode: MutableState<ThemeMode> = _themeMode

    fun toggleTheme() {
        _themeMode.value = when (_themeMode.value) {
            ThemeMode.Light -> ThemeMode.Dark
            ThemeMode.Dark -> ThemeMode.System
            ThemeMode.System -> ThemeMode.Light
        }
    }

    fun setTheme(mode: ThemeMode) {
        _themeMode.value = mode
    }
}

/**
 * Composable to provide theme state
 */
@Composable
fun rememberThemeState(): ThemeState {
    return remember { ThemeState() }
}
