package com.cdsar.alarmclock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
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
fun AlarmClockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content     = content,
    )
}
