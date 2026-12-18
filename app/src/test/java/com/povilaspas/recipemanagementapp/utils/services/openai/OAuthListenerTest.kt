package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.OAuthCallbackError
import com.povilaspas.recipemanagementapp.utils.result.Result
import com.povilaspas.recipemanagementapp.utils.services.OAuthCallbackServerRunner
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import java.net.Socket

class OAuthListenerTest {
    @Test fun timeoutClosesLoopbackPort() = runBlocking {
        val port = OAuthCallbackServerRunner().withServer("/auth/callback") { server ->
            assertEquals("http://127.0.0.1:${server.port}/auth/callback", server.redirectUri)
            assertEquals(Result.Error(OAuthCallbackError.Timeout), server.awaitCallback("state", 100))
            server.port
        }
        assertThrows(IOException::class.java) { Socket("127.0.0.1", port).close() }
        Unit
    }
}
