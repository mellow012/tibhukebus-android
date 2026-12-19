package com.tibhukebus.app.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = BrandTealSoft,
    onPrimaryContainer = BrandTealDark,
    secondary = BrandCoral,
    onSecondary = Color.White,
    secondaryContainer = BrandCoralSoft,
    onSecondaryContainer = Color(0xFF7A2A1E),
    background = BrandCream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = BrandCreamDeep,
    onSurfaceVariant = InkMuted,
    outline = OutlineStrong,
    outlineVariant = OutlineSoft,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerSoft,
    onErrorContainer = StatusDanger
)

/** The app is light-only for now; MainActivity forces light system bars to match. */
@Composable
fun TibhukebusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
