package sample.app.theme

import androidx.compose.runtime.Composable

/**
 * JVM system theme detection
 */
@Composable
actual fun isSystemInDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}
