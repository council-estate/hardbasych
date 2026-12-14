package com.hardbasych.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

val LocalSlangMode = compositionLocalOf { false }

private val DefaultDarkColorScheme = darkColorScheme(
    primary = AccentSky,
    onPrimary = TextOnLightAccent,
    primaryContainer = AccentSkyContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = TextOnLightAccent,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentTertiary,
    onTertiary = TextOnLightAccent,
    background = BgTop,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderLight,
    outlineVariant = GlassBorderSubtle,
    error = ErrorRed,
    onError = TextOnLightAccent,
    errorContainer = ErrorContainerDark,
    onErrorContainer = TextPrimary
)

private fun Color.safeOnColor(): Color =
    if (luminance() > 0.45f) TextOnLightAccent else TextPrimary

@Composable
fun HardbasychTheme(
    dynamicColor: Boolean = false,
    slangMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (dynamicColor) {
        val dynamic = dynamicDarkColorScheme(context)
        DefaultDarkColorScheme.copy(
            primary = dynamic.primary,
            onPrimary = dynamic.primary.safeOnColor(),
            primaryContainer = dynamic.primaryContainer,
            onPrimaryContainer = dynamic.primaryContainer.safeOnColor(),
            secondary = dynamic.secondary,
            onSecondary = dynamic.secondary.safeOnColor(),
            tertiary = dynamic.tertiary,
            onTertiary = dynamic.tertiary.safeOnColor()
        )
    } else {
        DefaultDarkColorScheme
    }

    CompositionLocalProvider(LocalSlangMode provides slangMode) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HardbasychTypography,
            shapes = HardbasychShapes,
            content = content
        )
    }
}
