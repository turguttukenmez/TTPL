package com.ttstream.plus.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TTColors.EmeraldPrimary,
    onPrimary = TTColors.TitaniumBg,
    primaryContainer = TTColors.TitaniumCard,
    secondary = TTColors.EmeraldLight,
    onSecondary = TTColors.TitaniumBg,
    background = TTColors.TitaniumBg,
    onBackground = TTColors.TextPrimary,
    surface = TTColors.TitaniumSurface,
    onSurface = TTColors.TextPrimary,
    surfaceVariant = TTColors.TitaniumSurface2,
    onSurfaceVariant = TTColors.TextSecondary,
    error = TTColors.ErrorRed,
    outline = TTColors.TitaniumBorder
)

private val LightColorScheme = lightColorScheme(
    primary = TTColors.EmeraldDark,
    onPrimary = Color.White,
    primaryContainer = TTColors.LightCard,
    background = TTColors.LightBackground,
    onBackground = Color(0xFF0D0D0D),
    surface = TTColors.LightSurface,
    onSurface = Color(0xFF1A1A1A),
    error = TTColors.ErrorRed
)

@Composable
fun TTStreamTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TTTypography,
        shapes = TTShapes,
        content = content
    )
}
