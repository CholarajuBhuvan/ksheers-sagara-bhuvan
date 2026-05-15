package com.example.ksheerasagara.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF10b981),
    secondary = Color(0xFF3b82f6),
    tertiary = Color(0xFFf59e0b)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF065f46),
    secondary = Color(0xFF1e40af),
    tertiary = Color(0xFF92400e),
    background = Color(0xFFfafaf9),
    surface = Color(0xFFffffff),
)

@Composable
fun KsheeraSagaraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
