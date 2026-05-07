package com.memorra.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Teal = Color(0xFF3D9E96)
val TealLight = Color(0xFF5BB8B0)
val TealDark = Color(0xFF2A7A73)
val Coral = Color(0xFFE8735A)
val SurfaceMint = Color(0xFFF0FAF9)
val TextPrimary = Color(0xFF1A2B2A)
val TextSecondary = Color(0xFF5A7A78)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDC),
    secondary = Coral,
    onSecondary = Color.White,
    background = SurfaceMint,
    surface = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Color(0xFFB0C4C2)
)

@Composable
fun MemorraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography(),
        content = content
    )
}
