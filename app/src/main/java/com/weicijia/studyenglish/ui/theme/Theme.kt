package com.weicijia.studyenglish.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B5CE2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E7FF),
    onPrimaryContainer = Color(0xFF21203F),
    secondary = Color(0xFFFFF3E2),
    onSecondary = Color(0xFF7C4E00),
    tertiary = Color(0xFFFF8A52),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF171B2C),
    surface = Color.White,
    onSurface = Color(0xFF171B2C),
    surfaceVariant = Color(0xFFEFF1F8),
    outline = Color(0xFFD6DAE8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8B6FF),
    onPrimary = Color(0xFF272756),
    background = Color(0xFF0F1220),
    onBackground = Color(0xFFF2F3F8),
    surface = Color(0xFF171B2C),
    onSurface = Color(0xFFF2F3F8),
    outline = Color(0xFF2A3046)
)

@Composable
fun StudyEnglishTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
