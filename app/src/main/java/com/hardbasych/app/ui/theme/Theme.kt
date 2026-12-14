package com.hardbasych.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.hardbasych.app.data.preferences.AppAccentPresets
import com.hardbasych.app.data.preferences.AppBaseTheme

val LocalSlangMode = compositionLocalOf { false }

data class BackdropPalette(
    val top: Color = BgTop,
    val bottom: Color = BgBottom,
    val glassSurface: Color = SurfaceGlass,
    val glassSurfaceElevated: Color = SurfaceGlassElevated
)

val LocalBackdropPalette = compositionLocalOf { BackdropPalette() }

fun parseHexColor(hex: String, fallback: Color = AccentSky): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)

private fun Color.safeOnColor(): Color =
    if (luminance() > 0.45f) TextOnLightAccent else TextPrimary

@Composable
fun HardbasychTheme(
    dynamicColor: Boolean = false,
    slangMode: Boolean = false,
    accentColorHex: String = AppAccentPresets.first(),
    baseTheme: AppBaseTheme = AppBaseTheme.OBSIDIAN,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val bgTop = remember(baseTheme) { parseHexColor(baseTheme.bgTopHex, BgTop) }
    val bgBottom = remember(baseTheme) { parseHexColor(baseTheme.bgBottomHex, BgBottom) }
    val surface = remember(baseTheme) { parseHexColor(baseTheme.surfaceHex, SurfaceDark) }
    val surfaceElevated = remember(baseTheme) { parseHexColor(baseTheme.surfaceElevatedHex, SurfaceElevated) }

    val backdropPalette = remember(bgTop, bgBottom, surface, surfaceElevated) {
        BackdropPalette(
            top = bgTop,
            bottom = bgBottom,
            glassSurface = surface.copy(alpha = 0.72f),
            glassSurfaceElevated = surfaceElevated.copy(alpha = 0.82f)
        )
    }

    val manualAccent = remember(accentColorHex) { parseHexColor(accentColorHex, AccentSky) }

    val baseScheme = darkColorScheme(
        primary = manualAccent,
        onPrimary = manualAccent.safeOnColor(),
        primaryContainer = manualAccent.copy(alpha = 0.22f),
        onPrimaryContainer = TextPrimary,
        secondary = AccentSecondary,
        onSecondary = TextOnLightAccent,
        secondaryContainer = surfaceElevated,
        onSecondaryContainer = TextPrimary,
        tertiary = AccentTertiary,
        onTertiary = TextOnLightAccent,
        background = bgTop,
        onBackground = TextPrimary,
        surface = surface,
        onSurface = TextPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = TextSecondary,
        outline = GlassBorderLight,
        outlineVariant = GlassBorderSubtle,
        error = ErrorRed,
        onError = TextOnLightAccent,
        errorContainer = ErrorContainerDark,
        onErrorContainer = TextPrimary
    )

    val colorScheme = if (dynamicColor) {
        val dynamic = dynamicDarkColorScheme(context)
        baseScheme.copy(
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
        baseScheme
    }

    CompositionLocalProvider(
        LocalSlangMode provides slangMode,
        LocalBackdropPalette provides backdropPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HardbasychTypography,
            shapes = HardbasychShapes,
            content = content
        )
    }
}
