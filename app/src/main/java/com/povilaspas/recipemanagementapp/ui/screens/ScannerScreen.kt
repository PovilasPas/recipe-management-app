package com.povilaspas.recipemanagementapp.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageAnalysis
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.povilaspas.recipemanagementapp.ui.components.camera.CameraPreview
import com.povilaspas.recipemanagementapp.ui.helpers.PermissionHelper

@Composable
fun ScannerScreen(
    analyzer: ImageAnalysis.Analyzer? = null,
    imageCapture: ImageCapture? = null,
    onCameraError: () -> Unit = {},
    controls: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var isCameraPermissionGranted by remember {
        mutableStateOf(
            PermissionHelper.isPermissionGranted(
                context,
                Manifest.permission.CAMERA
            )
        )
    }

    var shouldShowRationale by remember {
        mutableStateOf(
            PermissionHelper.shouldShowPermissionRationale(
                activity,
                Manifest.permission.CAMERA
            )
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isCameraPermissionGranted = granted

        shouldShowRationale =
            PermissionHelper.shouldShowPermissionRationale(
                activity,
                Manifest.permission.CAMERA
            )
    }

    LaunchedEffect(Unit) {
        if (!isCameraPermissionGranted) {
            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        isCameraPermissionGranted =
            PermissionHelper.isPermissionGranted(
                context,
                Manifest.permission.CAMERA
            )

        shouldShowRationale =
            PermissionHelper.shouldShowPermissionRationale(
                activity,
                Manifest.permission.CAMERA
            )
    }

    when {
        isCameraPermissionGranted -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    analyzer = analyzer,
                    imageCapture = imageCapture,
                    onCameraError = onCameraError
                )
                controls()
            }
        }

        shouldShowRationale -> {
            PermissionRationale(
                onRequestPermission = {
                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                }
            )
        }

        else -> {
            PermissionDenied(
                onRequestPermission = {
                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                },
                onOpenSettings = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts(
                            "package",
                            context.packageName,
                            null
                        )
                    )

                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
private fun PermissionRationale(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Allow camera access to use this feature.",
            fontSize = 12.sp
        )

        Button(onClick = onRequestPermission) {
            Text("Grant permission")
        }
    }
}

@Composable
private fun PermissionDenied(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Allow camera access to use this feature.",
            fontSize = 12.sp
        )

        Button(onClick = onRequestPermission) {
            Text("Try again")
        }

        Button(onClick = onOpenSettings) {
            Text("Open settings")
        }
    }
}
