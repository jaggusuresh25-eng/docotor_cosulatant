package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NaturalPrimary,
    onPrimary = NaturalOnPrimary,
    secondary = NaturalSecondary,
    onSecondary = NaturalOnSecondary,
    primaryContainer = NaturalContainer,
    onPrimaryContainer = NaturalOnContainer,
    background = Color(0xFF111E1D), // Dark slate-mint background
    onBackground = NaturalBackground,
    surface = Color(0xFF182A28),
    onSurface = NaturalBackground,
    error = NaturalError,
    onError = NaturalOnError,
    errorContainer = NaturalErrorContainer,
    onErrorContainer = NaturalOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = NaturalPrimary,
    onPrimary = NaturalOnPrimary,
    secondary = NaturalSecondary,
    onSecondary = NaturalOnSecondary,
    primaryContainer = NaturalContainer,
    onPrimaryContainer = NaturalOnContainer,
    background = NaturalBackground,
    onBackground = NaturalOnBackground,
    surface = Color.White,
    onSurface = NaturalOnBackground,
    error = NaturalError,
    onError = NaturalOnError,
    errorContainer = NaturalErrorContainer,
    onErrorContainer = NaturalOnErrorContainer
)

@Composable
fun MedicalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
