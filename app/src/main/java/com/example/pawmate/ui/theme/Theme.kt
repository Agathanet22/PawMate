package com.example.pawmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PawMateColorScheme = lightColorScheme(

    // Primary
    primary = PawPrimary,
    onPrimary = Color.White,
    primaryContainer = PawPrimaryLight,
    onPrimaryContainer = PawPrimaryDark,

    // Secondary
    secondary = PawAccent,
    onSecondary = PawTextPrimary,
    secondaryContainer = Color(0xFFFFE6C2),
    onSecondaryContainer = PawTextPrimary,

    // Tertiary
    tertiary = PawPrimaryDark,
    onTertiary = Color.White,
    tertiaryContainer = PawPrimaryLight,
    onTertiaryContainer = PawPrimaryDark,

    // Background
    background = PawBackground,
    onBackground = PawTextPrimary,

    // Surface
    surface = PawSurface,
    onSurface = PawTextPrimary,
    surfaceVariant = PawBackground,
    onSurfaceVariant = PawTextSecondary,

    // Border
    outline = PawBorder,
    outlineVariant = PawBorder,

    // Error
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun PawMateTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PawMateColorScheme,
        typography = Typography,
        content = content
    )
}