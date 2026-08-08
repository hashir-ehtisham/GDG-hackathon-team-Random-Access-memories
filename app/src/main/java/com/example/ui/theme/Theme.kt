package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = KombuGreen,
    onPrimary = Color.White,
    primaryContainer = TanVariant,
    onPrimaryContainer = CafeNoir,
    secondary = MossGreen,
    onSecondary = Color.White,
    background = BoneBackground,
    onBackground = CafeNoir,
    surface = BoneBackground,
    onSurface = CafeNoir,
    surfaceVariant = TanVariant,
    onSurfaceVariant = CafeNoir
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightMossPrimary,
    onPrimary = Color(0xFF181611),
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkTextPrimary,
    secondary = MossGardensSecondary,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary
)

@Composable
fun SafeerEMohallaTheme(
    themeMode: String = "SYSTEM", // "SYSTEM", "LIGHT", "DARK"
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
