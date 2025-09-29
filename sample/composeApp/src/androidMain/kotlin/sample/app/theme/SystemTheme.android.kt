package sample.app.theme

import androidx.compose.runtime.Composable

/**
 * Android system theme detection
 */
@Composable
actual fun isSystemInDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}
