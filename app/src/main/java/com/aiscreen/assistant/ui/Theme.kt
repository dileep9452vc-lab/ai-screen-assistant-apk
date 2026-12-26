package com.aiscreen.assistant.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgCharcoal = Color(0xFF0B0D10)
val SurfaceGraphite = Color(0xFF13161C)
val SurfaceElevated = Color(0xFF191D26)
val BorderHairline = Color(0xFF252A36)
val AccentBlue = Color(0xFF38BDF8)
val AccentViolet = Color(0xFF8B5CF6)
val TextPrimary = Color(0xFFE8ECF2)
val TextMuted = Color(0xFF8E98A8)

private val AssistantColors = darkColorScheme(
    primary = AccentBlue,
    secondary = AccentViolet,
    background = BgCharcoal,
    surface = SurfaceGraphite,
    surfaceVariant = SurfaceElevated,
    onPrimary = Color(0xFF071019),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted
)

@Composable
fun AssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AssistantColors, content = content)
}