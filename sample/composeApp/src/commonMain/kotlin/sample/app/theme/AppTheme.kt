package sample.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue

/**
 * CompositionLocal for app colors
 */
val LocalAppColors = compositionLocalOf { LightColors }

/**
 * Theme provider that manages theme state and provides colors
 */
@Composable
fun AppTheme(
    themeState: ThemeState,
    content: @Composable () -> Unit
) {
    val themeMode by themeState.themeMode
    val systemInDarkTheme = isSystemInDarkTheme()

    val colors = when (themeMode) {
        ThemeMode.Light -> LightColors
        ThemeMode.Dark -> DarkColors
        ThemeMode.System -> if (systemInDarkTheme) DarkColors else LightColors
    }

    CompositionLocalProvider(
        LocalAppColors provides colors,
        content = content
    )
}

/**
 * Access current app colors
 */
object AppTheme {
    val colors: AppColors
        @Composable
        get() = LocalAppColors.current
}
