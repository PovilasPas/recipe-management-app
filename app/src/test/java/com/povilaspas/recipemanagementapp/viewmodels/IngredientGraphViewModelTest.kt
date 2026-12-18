package com.povilaspas.recipemanagementapp.viewmodels

import com.povilaspas.recipemanagementapp.utils.data.NavigationEvent
import com.povilaspas.recipemanagementapp.utils.data.PhotoCapture
import com.povilaspas.recipemanagementapp.utils.services.EventSink
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class IngredientGraphViewModelTest {
    private val navigation = EventSink<NavigationEvent>()
    private val owner = IngredientGraphViewModel(navigation)

    @Test fun photoGoesOnlyToTheOriginatingPhotoChannel() = runBlocking {
        val other = IngredientGraphViewModel(navigation)
        val jpeg = byteArrayOf(1, 2, 3)
        owner.onPhotoCaptured(jpeg)
        val captured = owner.photoChannel.tryReceive().getOrThrow() as PhotoCapture.Captured
        assertArrayEquals(jpeg, captured.jpeg)
        assertTrue(owner.photoChannel.tryReceive().isFailure)
        assertTrue(owner.barcodeChannel.tryReceive().isFailure)
        assertTrue(other.photoChannel.tryReceive().isFailure)
        assertEquals(NavigationEvent.NavigateBack, withTimeout(1000) { navigation.flow.first() })
    }

    @Test fun cameraFailureDoesNotProduceImageOrBarcode() {
        owner.onCameraFailed()
        assertEquals(PhotoCapture.Failed, owner.photoChannel.tryReceive().getOrThrow())
        assertTrue(owner.barcodeChannel.tryReceive().isFailure)
    }
}
