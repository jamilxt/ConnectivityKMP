package sample.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Provides system insets padding for edge-to-edge support
 */
@Composable
expect fun getSystemInsetsPadding(): PaddingValues

/**
 * Modifier to apply system insets padding
 */
@Composable
fun Modifier.systemInsetsPadding(): Modifier {
    return this.windowInsetsPadding(WindowInsets.systemBars)
}
