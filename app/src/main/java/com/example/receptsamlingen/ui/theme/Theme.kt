package com.example.receptsamlingen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SageGreen,
    onPrimary = White,

    secondary = MutedGreen,
    onSecondary = White,

    tertiary = TerracottaRed,
    onTertiary = White,

    background = Cream,
    onBackground = ForestGreen,

    surface = Cream,
    onSurface = ForestGreen,

    surfaceVariant = LightSage,
    onSurfaceVariant = MutedGreen,

    outline = SageGreen
)

private val DarkColorScheme = darkColorScheme(
    primary = SageGreen,
    onPrimary = White,

    secondary = MutedGreen,
    onSecondary = White,

    tertiary = TerracottaRed,
    onTertiary = White,

    background = Color(0xFF20291F),
    onBackground = Cream,

    surface = Color(0xFF293329),
    onSurface = Cream,

    surfaceVariant = ForestGreen,
    onSurfaceVariant = LightSage,

    outline = SageGreen
)

@Composable
fun ReceptsamlingenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}