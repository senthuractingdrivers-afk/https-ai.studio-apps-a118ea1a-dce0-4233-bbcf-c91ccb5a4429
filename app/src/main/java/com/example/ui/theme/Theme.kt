package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SenthurGold,
    onPrimary = SenthurNavy,
    secondary = HighlightPill,
    onSecondary = SenthurGoldDark,
    background = SenthurGoldDark,
    onBackground = SenthurCream,
    surface = SenthurNavy,
    onSurface = SenthurCream,
    error = SenthurCrimson
)

private val LightColorScheme = lightColorScheme(
    primary = SenthurNavy,
    onPrimary = Color.White,
    secondary = SenthurGold,
    onSecondary = SenthurGoldDark,
    background = SenthurCream,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    error = SenthurCrimson
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
