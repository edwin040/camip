package com.colorpalette.camera.presentation.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable
private fun PlaceholderScreen(title: String, padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Modul ini dijadwalkan pada tahap pengembangan berikutnya.")
    }
}
@Composable fun PresetsScreen(padding: PaddingValues) = PlaceholderScreen("Presets", padding)
@Composable fun GalleryScreen(padding: PaddingValues) = PlaceholderScreen("Gallery", padding)
@Composable fun SettingsScreen(padding: PaddingValues) = PlaceholderScreen("Settings", padding)
