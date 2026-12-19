package com.tibhukebus.app.foundation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = TibhukeTeal,
    onPrimary = Color.White,
    secondary = TibhukeCoral,
    onSecondary = Color.White,
    background = TibhukeBackground,
    onBackground = TibhukeText,
    surface = TibhukeSurface,
    onSurface = TibhukeText,
    onSurfaceVariant = TibhukeOnSurfaceVariant,
    outline = TibhukeOutline
)

@Composable
fun TibhukebusTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightScheme, content = content)
}
