package com.povilaspas.recipemanagementapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.mlkit.vision.barcode.common.Barcode
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.utils.data.BarcodeData
import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.PhotoCapture
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel

class IngredientGraphViewModel(
    private val navigationEventSink: EventSink<NavigationEvent>
) : ViewModel() {
    private val barcodes = Channel<BarcodeData>(Channel.CONFLATED)
    val barcodeChannel: ReceiveChannel<BarcodeData> get() = barcodes

    private val photos = Channel<PhotoCapture>(Channel.CONFLATED)
    val photoChannel: ReceiveChannel<PhotoCapture> get() = photos

    fun onBarcodeDetected(barcode: Barcode) {
        barcode.rawValue?.let { returnCapture(barcodes, BarcodeData(it)) }
    }

    fun onPhotoCaptured(jpeg: ByteArray) {
        returnCapture(photos, PhotoCapture.Captured(jpeg))
    }

    fun onCameraFailed() {
        returnCapture(photos, PhotoCapture.Failed)
    }

    private fun <T> returnCapture(channel: Channel<T>, capture: T) {
        if (channel.trySend(capture).isSuccess) {
            navigationEventSink.trySendEvent(NavigationEvent.NavigateBack)
        }
    }

    override fun onCleared() {
        barcodes.cancel()
        photos.cancel()
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MainApplication

                IngredientGraphViewModel(application.navigationEventSink)
            }
        }
    }
}
