package com.colorpalette.camera.presentation.screens

import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.MeteringPointFactory
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.TimeUnit

@Composable
fun CameraHomeScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(5f) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) cameraError = "Izin kamera diperlukan untuk menggunakan fitur pemotretan."
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            imageCapture = null
            activeCamera = null
        }
    }

    LaunchedEffect(hasCameraPermission, useFrontCamera, previewView, lifecycleOwner) {
        val view = previewView
        if (!hasCameraPermission || view == null) return@LaunchedEffect
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = view.surfaceProvider }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                provider.unbindAll()
                val camera = provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                imageCapture = capture
                activeCamera = camera
                maxZoom = camera.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f
                zoomRatio = 1f
                cameraError = null
            } catch (error: Exception) {
                cameraError = error.localizedMessage ?: "Kamera tidak dapat dijalankan pada perangkat ini."
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF08090B)).padding(contentPadding)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("COLOR PALETTE", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("PHOTO  ·  AUTO", color = Color(0xFFE6D4C9), style = MaterialTheme.typography.labelLarge)
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).also {
                            it.scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewView = it
                        }
                    },
                    modifier = Modifier.fillMaxSize().pointerInput(activeCamera) {
                        detectTapGestures { offset ->
                            val camera = activeCamera ?: return@detectTapGestures
                            val point = previewView?.meteringPointFactory?.createPoint(offset.x, offset.y)
                                ?: return@detectTapGestures
                            camera.cameraControl.startFocusAndMetering(
                                FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                                    .setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                            )
                        }
                    }
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Akses kamera belum diberikan", color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { permissionLauncher.launch(android.Manifest.permission.CAMERA) }) { Text("Izinkan kamera") }
                }
            }
            cameraError?.let {
                Surface(color = Color(0xCC15171B), shape = MaterialTheme.shapes.medium, modifier = Modifier.align(Alignment.TopCenter).padding(12.dp)) {
                    Text(it, color = Color.White, modifier = Modifier.padding(12.dp))
                }
            }
        }

        if (hasCameraPermission && activeCamera != null) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ZOOM", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Text(String.format("%.1fx", zoomRatio), color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                Slider(
                    value = zoomRatio.coerceIn(1f, maxZoom.coerceAtLeast(1f)),
                    onValueChange = { value ->
                        zoomRatio = value
                        activeCamera?.cameraControl?.setZoomRatio(value)
                    },
                    valueRange = 1f..maxZoom.coerceAtLeast(1.01f)
                )
                Text("Ketuk area preview untuk fokus dan mengatur eksposur otomatis.", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { useFrontCamera = !useFrontCamera }, enabled = hasCameraPermission) {
                Icon(Icons.Default.FlipCameraAndroid, contentDescription = "Ganti kamera", tint = Color.White)
            }
            IconButton(
                onClick = { takePhoto(context, imageCapture) },
                enabled = hasCameraPermission && imageCapture != null,
                modifier = Modifier.size(82.dp).background(Color.White, CircleShape)
            ) {
                Box(Modifier.size(68.dp).background(Color(0xFFF5F5F5), CircleShape))
            }
            Spacer(Modifier.size(48.dp))
        }
        Text("CameraX · Tap to focus · Zoom", color = Color.Gray, style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
    }
}

private fun takePhoto(context: Context, imageCapture: ImageCapture?) {
    if (imageCapture == null) return
    val pictures = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES) ?: context.filesDir
    val outputDirectory = File(pictures, "ColorPaletteCamera").apply { mkdirs() }
    val photoFile = File(outputDirectory, "CPC_${System.currentTimeMillis()}.jpg")
    val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
    imageCapture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
            Toast.makeText(context, "Foto tersimpan: ${photoFile.name}", Toast.LENGTH_SHORT).show()
        }
        override fun onError(exception: ImageCaptureException) {
            Toast.makeText(context, "Gagal mengambil foto: ${exception.message}", Toast.LENGTH_LONG).show()
        }
    })
}
