package sample.app.theme

import androidx.compose.runtime.Composable

/**
 * iOS system theme detection
 */
@Composable
actual fun isSystemInDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}
