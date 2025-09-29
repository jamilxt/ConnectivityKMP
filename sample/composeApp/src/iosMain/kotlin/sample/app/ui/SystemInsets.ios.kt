package sample.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable

/**
 * iOS system insets implementation - uses safe area
 */
@Composable
actual fun getSystemInsetsPadding(): PaddingValues {
    return WindowInsets.safeDrawing.asPaddingValues()
}
