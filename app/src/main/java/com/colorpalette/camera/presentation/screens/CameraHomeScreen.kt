package com.colorpalette.camera.presentation.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
@Composable
fun CameraHomeScreen(contentPadding: PaddingValues) {
    Column(Modifier.fillMaxSize().background(Color(0xFF08090B)).padding(contentPadding)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("COLOR PALETTE", color = Color.White)
            Text("AUTO", color = Color.LightGray)
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp).background(Color(0xFF17191D)),
            contentAlignment = Alignment.Center
        ) {
            Text("CAMERA ENGINE BELUM DIIMPLEMENTASIKAN", color = Color(0xFFB7BBC4))
        }
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Foundation Preview", color = Color.LightGray)
            Spacer(Modifier.height(18.dp))
            Box(Modifier.size(76.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(64.dp).background(Color(0xFFF8F8F8), CircleShape))
            }
            Spacer(Modifier.height(12.dp))
            Text("Tahap 1 · Camera module belum aktif", color = Color.Gray)
        }
    }
}
