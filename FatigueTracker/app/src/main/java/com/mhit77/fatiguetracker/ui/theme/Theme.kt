package com.mhit77.fatiguetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FatigueColorScheme = lightColorScheme(
    primary = PrimaryBrown,
    onPrimary = PaperSurface,
    secondary = MorningAccent,
    tertiary = EveningAccent,
    background = PaperBackground,
    surface = PaperSurface,
    onBackground = PaperOnSurface,
    onSurface = PaperOnSurface
)

@Composable
fun FatigueTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FatigueColorScheme,
        typography = Typography(),
        content = content
    )
}
