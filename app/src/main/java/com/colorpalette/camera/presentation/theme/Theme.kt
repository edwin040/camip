package com.colorpalette.camera.presentation.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val CameraDarkScheme = darkColorScheme(
    primary = Color(0xFFE6D4C9), secondary = Color(0xFFB8C7C5),
    background = Color(0xFF08090B), surface = Color(0xFF15171B),
    onPrimary = Color(0xFF211A17), onBackground = Color(0xFFF4F4F4),
    onSurface = Color(0xFFF4F4F4)
)
@Composable
fun ColorPaletteCameraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CameraDarkScheme, content = content)
}
