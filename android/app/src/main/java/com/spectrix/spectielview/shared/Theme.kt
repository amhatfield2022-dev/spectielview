package com.spectrix.spectielview.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Bright glass palette from the approved design previews:
// white surfaces, dark readable ink, cyan accents.
val Ink = Color(0xFF0B2239)
val InkSoft = Color(0xFF54707F)
val Cyan = Color(0xFF19BFFF)
val CyanBright = Color(0xFF29B6EC)
val CyanPale = Color(0xFFE3F4FB)
val GlassBorder = Color(0xFFD9EDF5)
val PresenceGreen = Color(0xFF22C55E)
val DangerRed = Color(0xFFEF4444)
val AmberWarn = Color(0xFFD97706)

private val SpectielColors = lightColorScheme(
    primary = Cyan,
    onPrimary = Color.White,
    background = Color(0xFFF6FBFD),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = CyanPale,
    onSurfaceVariant = InkSoft,
    outline = GlassBorder,
    error = DangerRed
)

@Composable
fun SpectielViewTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SpectielColors, content = content)
}
