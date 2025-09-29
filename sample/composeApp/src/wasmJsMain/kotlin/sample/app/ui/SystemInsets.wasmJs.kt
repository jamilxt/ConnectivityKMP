package sample.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * WebAssembly system insets implementation - web doesn't need insets
 */
@Composable
actual fun getSystemInsetsPadding(): PaddingValues {
    return PaddingValues(0.dp)
}
