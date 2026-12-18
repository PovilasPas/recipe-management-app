package com.povilaspas.recipemanagementapp.utils.services

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class EventSink<T> {
    private val _channel = Channel<T>(capacity = Channel.BUFFERED)
    val flow = _channel.receiveAsFlow()

    suspend fun sendEvent(event: T) {
        _channel.send(event)
    }

    fun trySendEvent(event: T) {
        _channel.trySend(event)
    }
}