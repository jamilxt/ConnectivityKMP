package sample.app.theme

import androidx.compose.runtime.Composable

/**
 * Platform-specific system theme detection
 */
@Composable
expect fun isSystemInDarkTheme(): Boolean
