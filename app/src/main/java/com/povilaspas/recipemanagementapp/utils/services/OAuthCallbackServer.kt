package com.povilaspas.recipemanagementapp.utils.services

import android.net.Uri
import com.povilaspas.recipemanagementapp.utils.data.OAuthCallbackError
import com.povilaspas.recipemanagementapp.utils.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withTimeoutOrNull
import java.nio.channels.ClosedByInterruptException
import java.nio.channels.ServerSocketChannel
import androidx.core.net.toUri
import kotlinx.coroutines.currentCoroutineContext
import java.io.Closeable
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.channels.Channels
import java.nio.channels.SocketChannel
import kotlin.time.Duration.Companion.milliseconds

class OAuthCallbackServer internal constructor(
    private val channel: ServerSocketChannel,
    private val callbackPath: String
) : Closeable {

    companion object {
        private const val MAX_LINE_LENGTH = 16_384
        private const val MAX_HEADERS = 100

        private const val DEFAULT_TIMEOUT_MILLIS = 300_000L
    }

    val host: String =
        checkNotNull(channel.socket().inetAddress.hostAddress)

    val port: Int = channel.socket().localPort

    val redirectUri: String =
        "http://$host:$port$callbackPath"

    suspend fun awaitCallback(
        expectedState: String,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
        dispatcher: CoroutineDispatcher = Dispatchers.IO
    ): Result<Uri, OAuthCallbackError> {

        if (timeoutMillis <= 0) {
            return Result.Error(
                OAuthCallbackError.InvalidTimeout
            )
        }

        val callback = withTimeoutOrNull(timeoutMillis.milliseconds) {
            awaitValidCallback(
                expectedState = expectedState,
                dispatcher = dispatcher
            )
        }

        return if (callback != null) {
            Result.Success(callback)
        } else {
            Result.Error(OAuthCallbackError.Timeout)
        }
    }

    private suspend fun awaitValidCallback(
        expectedState: String,
        dispatcher: CoroutineDispatcher
    ): Uri {
        try {
            return runInterruptible(dispatcher) {
                waitForCallback(expectedState)
            }
        } catch (e: ClosedByInterruptException) {
            currentCoroutineContext().ensureActive()
            throw e
        }
    }

    private fun waitForCallback(
        expectedState: String
    ): Uri {
        while (true) {
            val callback = channel.accept().use { client ->
                handleRequest(
                    client = client,
                    expectedState = expectedState
                )
            }

            if (callback != null) {
                return callback
            }
        }
    }

    private fun handleRequest(
        client: SocketChannel,
        expectedState: String
    ): Uri? {

        val input = Channels
            .newInputStream(client)
            .buffered()

        val requestLine = readLine(input)
            ?: return null

        val parts = requestLine.split(" ")

        if (parts.size != 3 || parts[0] != "GET") {
            respond(client, 400, "Invalid request")
            return null
        }

        var headersComplete = false

        for (index in 0 until MAX_HEADERS) {
            val header = readLine(input)
                ?: return null

            if (header.isEmpty()) {
                headersComplete = true
                break
            }
        }

        if (!headersComplete) {
            respond(client, 400, "Invalid headers")
            return null
        }

        val requestTarget = parts[1]

        if (!requestTarget.startsWith("/")) {
            respond(client, 400, "Invalid request target")
            return null
        }

        val uri = "http://$host:$port$requestTarget".toUri()

        if (uri.encodedPath != callbackPath) {
            respond(client, 404, "Not found")
            return null
        }

        val states = uri.getQueryParameters("state")

        if (states.size != 1 ||
            states.single() != expectedState
        ) {
            respond(
                client,
                400,
                "Invalid authorization state"
            )

            return null
        }

        respond(
            client,
            200,
            oauthReturnPage,
            contentType = "text/html"
        )

        return uri
    }

    private fun readLine(
        input: InputStream
    ): String? {
        val line = StringBuilder()

        repeat(MAX_LINE_LENGTH) {
            when (val byte = input.read()) {
                -1 -> return null

                10 -> return line
                    .toString()
                    .removeSuffix("\r")

                else -> line.append(byte.toChar())
            }
        }

        return null
    }

    private fun respond(
        client: SocketChannel,
        statusCode: Int,
        message: String,
        contentType: String = "text/plain"
    ) {
        val status = when (statusCode) {
            200 -> "OK"
            400 -> "Bad Request"
            404 -> "Not Found"
            else -> "Error"
        }

        val body = message.encodeToByteArray()

        val headers = buildString {
            append("HTTP/1.1 $statusCode $status\r\n")
            append("Content-Type: $contentType; charset=utf-8\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Cache-Control: no-store\r\n")
            append("Referrer-Policy: no-referrer\r\n")
            append("Connection: close\r\n")
            append("\r\n")
        }

        val response = ByteBuffer.wrap(
            headers.encodeToByteArray() + body
        )

        while (response.hasRemaining()) {
            client.write(response)
        }
    }

    override fun close() {
        channel.close()
    }
}
