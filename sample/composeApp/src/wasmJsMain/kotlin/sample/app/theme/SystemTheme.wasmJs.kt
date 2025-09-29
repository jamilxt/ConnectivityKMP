package sample.app.theme

import androidx.compose.runtime.Composable

/**
 * WebAssembly system theme detection
 */
@Composable
actual fun isSystemInDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}
