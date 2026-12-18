package com.povilaspas.recipemanagementapp.utils.services

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.io.Closeable

class BarcodeDetector(
    private val frameInterval: Int = 10,
    private val onBarcodeDetected: (Barcode) -> Unit
) : ImageAnalysis.Analyzer, Closeable {
    private val scanner = BarcodeScanning
        .getClient(
            BarcodeScannerOptions
                .Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E
                )
                .build()
        )

    private var currentFrameNr = 1

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        if (!shouldFrameBeProcessed()) {
            incrementFrameNr()
            image.close()

            return
        }

        resetFrameNr()

        val mediaImage = image.image

        if (mediaImage == null) {
            image.close()

            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.let(onBarcodeDetected)
            }
            .addOnCompleteListener {
                image.close()
            }
    }

    override fun close() {
        scanner.close()
    }

    private fun shouldFrameBeProcessed(): Boolean {
        return currentFrameNr % frameInterval == 0
    }

    private fun incrementFrameNr() {
        currentFrameNr++
    }

    private fun resetFrameNr() {
        currentFrameNr = 1
    }
}