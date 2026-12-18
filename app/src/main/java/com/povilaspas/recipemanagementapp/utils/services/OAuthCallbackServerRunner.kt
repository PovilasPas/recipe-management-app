package com.povilaspas.recipemanagementapp.utils.services

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import java.net.InetSocketAddress
import java.nio.channels.ServerSocketChannel

class OAuthCallbackServerRunner {
    companion object {
        private const val HOST = "127.0.0.1"
        private const val PORT = 0
        private const val BACKLOG = 5
    }

    suspend fun <T> withServer(
        callbackPath: String,
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        action: suspend (OAuthCallbackServer) -> T
    ): T {
        val caller = currentCoroutineContext().minusKey(Job)
        return withContext(dispatcher) {
            ServerSocketChannel.open().use { channel ->
                channel.bind(InetSocketAddress(HOST, PORT), BACKLOG)
                val server = OAuthCallbackServer(channel, callbackPath)
                withContext(caller) { action(server) }
            }
        }
    }
}
