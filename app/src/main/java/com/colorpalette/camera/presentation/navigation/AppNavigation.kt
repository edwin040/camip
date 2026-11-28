package com.colorpalette.camera.presentation.navigation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.colorpalette.camera.presentation.screens.*
private data class Destination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val destinations = listOf(
    Destination("camera", "Camera", Icons.Default.PhotoCamera),
    Destination("presets", "Presets", Icons.Default.Filter),
    Destination("gallery", "Gallery", Icons.Default.Collections),
    Destination("settings", "Settings", Icons.Default.Settings)
)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    Scaffold(bottomBar = {
        NavigationBar {
            destinations.forEach { destination ->
                NavigationBarItem(
                    selected = route == destination.route,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = destination.label) },
                    label = { Text(destination.label) }
                )
            }
        }
    }) { padding ->
        NavHost(navController, startDestination = "camera") {
            composable("camera") { CameraHomeScreen(padding) }
            composable("presets") { PresetsScreen(padding) }
            composable("gallery") { GalleryScreen(padding) }
            composable("settings") { SettingsScreen(padding) }
        }
    }
}
