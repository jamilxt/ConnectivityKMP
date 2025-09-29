package sample.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sample.app.theme.AppTheme
import sample.app.theme.ThemeMode
import sample.app.theme.ThemeState

@Composable
fun ThemeSwitcher(
    themeState: ThemeState,
    modifier: Modifier = Modifier
) {
    val currentMode by themeState.themeMode

    Row(
        modifier = modifier
            .background(
                AppTheme.colors.surfaceVariant,
                RoundedCornerShape(24.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ThemeButton(
            text = "☀️",
            label = "Light",
            isSelected = currentMode == ThemeMode.Light,
            onClick = { themeState.setTheme(ThemeMode.Light) }
        )

        ThemeButton(
            text = "🌙",
            label = "Dark",
            isSelected = currentMode == ThemeMode.Dark,
            onClick = { themeState.setTheme(ThemeMode.Dark) }
        )

        ThemeButton(
            text = "🔄",
            label = "Auto",
            isSelected = currentMode == ThemeMode.System,
            onClick = { themeState.setTheme(ThemeMode.System) }
        )
    }
}

@Composable
private fun ThemeButton(
    text: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) AppTheme.colors.primary else Color.Transparent
    val textColor = if (isSelected) Color.White else AppTheme.colors.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BasicText(
                text = text,
                style = TextStyle(fontSize = 16.sp)
            )
            BasicText(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = textColor
                )
            )
        }
    }
}
