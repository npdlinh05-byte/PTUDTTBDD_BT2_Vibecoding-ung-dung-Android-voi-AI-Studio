package com.tnut.dangkygcn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = TnutPrimary,
    onPrimary = TnutOnPrimary,
    primaryContainer = TnutPrimaryContainer,
    onPrimaryContainer = TnutOnPrimaryContainer,
    secondary = TnutSecondary,
    onSecondary = TnutOnSecondary,
    secondaryContainer = TnutSecondaryContainer,
    onSecondaryContainer = TnutOnSecondaryContainer,
    background = TnutBackground,
    onBackground = TnutOnBackground,
    surface = TnutSurface,
    onSurface = TnutOnSurface,
    surfaceVariant = TnutSurfaceVariant,
    onSurfaceVariant = TnutOnSurfaceVariant,
    outline = TnutOutline,
    outlineVariant = TnutOutlineVariant,
    error = StatusErrorText,
    errorContainer = StatusErrorBg
)

@Composable
fun DangKyGcnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = TnutTypography,
        content = content
    )
}
