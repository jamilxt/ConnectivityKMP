package sample.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable

/**
 * Android system insets implementation
 */
@Composable
actual fun getSystemInsetsPadding(): PaddingValues {
    return WindowInsets.systemBars.asPaddingValues()
}
