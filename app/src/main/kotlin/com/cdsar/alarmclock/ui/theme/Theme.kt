package com.cdsar.alarmclock.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Fallback scheme used when no theme has been loaded from DataStore yet. */
internal val DefaultColorScheme: ColorScheme = lightColorScheme(
    primary            = TealPrimary,
    onPrimary          = TealOnPrimary,
    primaryContainer   = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,

    secondary            = TealSecondary,
    onSecondary          = TealOnSecondary,
    secondaryContainer   = TealSecondaryContainer,
    onSecondaryContainer = TealOnSecondaryContainer,

    tertiary            = TealTertiary,
    onTertiary          = TealOnTertiary,
    tertiaryContainer   = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,

    error            = TealError,
    onError          = TealOnError,
    errorContainer   = TealErrorContainer,
    onErrorContainer = TealOnErrorContainer,

    background   = TealBackground,
    onBackground = TealOnBackground,

    surface          = TealSurface,
    onSurface        = TealOnSurface,
    surfaceVariant   = TealSurfaceVariant,
    onSurfaceVariant = TealOnSurfaceVariant,

    outline        = TealOutline,
    outlineVariant = TealOutlineVariant,
    scrim          = TealScrim,

    inverseSurface   = TealInverseSurface,
    inverseOnSurface = TealInverseOnSurface,
    inversePrimary   = TealInversePrimary,
)

@Composable
fun AlarmClockTheme(
    colorScheme: ColorScheme = DefaultColorScheme,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme,
        content     = content,
    )
}
