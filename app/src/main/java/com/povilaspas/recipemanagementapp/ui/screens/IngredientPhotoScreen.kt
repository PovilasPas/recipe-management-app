package com.povilaspas.recipemanagementapp.ui.screens

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Size
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.povilaspas.recipemanagementapp.ui.theme.extensions.ExtendedTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@Composable
internal fun IngredientPhotoScreen(
    onPhoto: (ByteArray) -> Unit,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var capturing by remember { mutableStateOf(false) }
    val capture = remember {
        val resolution = ResolutionStrategy(
            Size(1280, 960), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
        )
        ImageCapture.Builder()
            .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(resolution).build())
            .build()
    }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding()) {
            Text(
                "Estimate nutrition",
                modifier = Modifier.padding(ExtendedTheme.spacing.md),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Center one ingredient. The photo will be analyzed and an estimate of nutritional value per 100g of the ingredient will be provided.",
                modifier = Modifier.padding(horizontal = ExtendedTheme.spacing.md)
                    .padding(bottom = ExtendedTheme.spacing.sm),
                style = MaterialTheme.typography.bodyMedium
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ScannerScreen(imageCapture = capture, onCameraError = onError) {
                    Button(
                        modifier = Modifier.padding(ExtendedTheme.spacing.md),
                        enabled = !capturing,
                        onClick = {
                            capturing = true
                            capture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onError(exception: ImageCaptureException) {
                                        scope.launch { onError() }
                                    }

                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        scope.launch {
                                            try {
                                                val jpeg = withContext(Dispatchers.Default) { image.encodePhoto() }
                                                onPhoto(jpeg)
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (_: Exception) {
                                                onError()
                                            }
                                        }.invokeOnCompletion { image.close() }
                                    }
                                }
                            )
                        }
                    ) { Text(if (capturing) "Capturing…" else "Take photo and analyze") }
                }
            }
        }
    }
}

// Re-encode pixels in memory so the upload contains no camera metadata.
private fun ImageProxy.encodePhoto(): ByteArray {
    val source = toBitmap()
    val transform = Matrix().apply {
        val scale = minOf(1f, 1280f / maxOf(source.width, source.height))
        postScale(scale, scale)
        postRotate(imageInfo.rotationDegrees.toFloat())
    }
    val bitmap = Bitmap.createBitmap(source, 0, 0, source.width, source.height, transform, true)
    return try {
        val output = ByteArrayOutputStream()
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output))
        output.toByteArray()
    } finally {
        if (bitmap !== source) bitmap.recycle()
        source.recycle()
    }
}
