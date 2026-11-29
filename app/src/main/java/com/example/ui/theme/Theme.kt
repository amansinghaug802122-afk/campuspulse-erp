package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusLightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoDark,
    secondary = VioletSecondary,
    onSecondary = White,
    secondaryContainer = VioletContainer,
    onSecondaryContainer = Slate900,
    tertiary = EmeraldAccent,
    onTertiary = White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Slate900,
    background = Slate50,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate200,
    error = RoseAccent,
    onError = White,
    errorContainer = RoseContainer,
    onErrorContainer = RoseAccent,
)

private val CampusDarkColorScheme = darkColorScheme(
    primary = IndigoContainer,
    onPrimary = Slate900,
    primaryContainer = IndigoDark,
    onPrimaryContainer = White,
    secondary = VioletContainer,
    onSecondary = Slate900,
    secondaryContainer = VioletSecondary,
    onSecondaryContainer = White,
    tertiary = EmeraldContainer,
    onTertiary = Slate900,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    error = RoseContainer,
    onError = Slate900,
)

val CampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CampusPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) CampusDarkColorScheme else CampusLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content,
    )
}
