package com.povilaspas.recipemanagementapp.ui.components.camera

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    analyzer: ImageAnalysis.Analyzer? = null,
    imageCapture: ImageCapture? = null,
    onCameraError: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var surfaceRequest by remember {
        mutableStateOf<SurfaceRequest?>(null)
    }

    val preview = remember {
        Preview
            .Builder()
            .build()
            .also { preview ->
                preview.setSurfaceProvider { request ->
                    surfaceRequest = request
                }
            }
    }

    val imageAnalysis = remember(analyzer) {
        analyzer?.let {
            ImageAnalysis
                .Builder()
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                )
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(
                        ContextCompat.getMainExecutor(context),
                        analyzer
                    )
                }
        }
    }

    val useCases = listOfNotNull(preview, imageAnalysis, imageCapture)

    DisposableEffect(lifecycleOwner, preview, imageAnalysis, imageCapture) {
        var isDisposed = false
        var cameraProvider: ProcessCameraProvider? = null

        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener(
            {
                if (isDisposed) return@addListener

                try {
                    val provider = providerFuture.get()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        *useCases.toTypedArray()
                    )
                    cameraProvider = provider
                } catch (_: Exception) {
                    onCameraError()
                }

            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            isDisposed = true
            surfaceRequest = null
            cameraProvider?.unbind(*useCases.toTypedArray())
        }
    }

    surfaceRequest?.let { request ->
        CameraXViewfinder(
            surfaceRequest = request,
            modifier = modifier
        )
    }
}
