package com.emotionaldiary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = DeepBlue,
    onPrimary = Color.White,
    primaryContainer = MistBlue,
    onPrimaryContainer = TextPrimary,
    secondary = SoftTeal,
    onSecondary = Color.White,
    background = WarmSand,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = MistBlue,
    onSurfaceVariant = TextMuted,
)

private val DarkColors = darkColorScheme(
    primary = MistBlue,
    onPrimary = DeepBlue,
    primaryContainer = Color(0xFF2A4A6F),
    onPrimaryContainer = MistBlue,
    secondary = SoftTeal,
    onSecondary = Color.Black,
    background = Color(0xFF121820),
    onBackground = Color(0xFFE8EEF5),
    surface = Color(0xFF1A2330),
    onSurface = Color(0xFFE8EEF5),
)

@Composable
fun EmotionalDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
