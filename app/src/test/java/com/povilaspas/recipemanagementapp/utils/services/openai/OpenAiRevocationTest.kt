package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiIdentity
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiTokens
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiTokenApi
import kotlinx.coroutines.runBlocking
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import java.io.IOException

class OpenAiRevocationTest {
    private val account = OpenAiAccount(
        "issued", OpenAiIdentity("issuer", "subject"),
        OpenAiTokens("access", "refresh+token=", "id", "Bearer", emptySet(), 3600, 0)
    )
    private val requests = mutableListOf<Request>()
    private val cleared = mutableListOf<OpenAiAccount>()

    private fun disconnect(vararg statuses: Int) = runBlocking {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests.add(request)
            val status = statuses.getOrNull(requests.lastIndex) ?: 400
            if (status == 0) throw IOException("offline")
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(status).message("test").body("".toResponseBody()).build()
        }.build()
        val api = Retrofit.Builder().baseUrl("https://auth.openai.com/")
            .client(client).build().create(OpenAiTokenApi::class.java)
        revokeSession(account, api) { cleared.add(it) }
    }

    @Test fun postsRefreshTokenAndClearsAfterEmptySuccess() {
        disconnect(200)
        val request = requests.single()
        assertEquals("POST", request.method)
        assertEquals("https://auth.openai.com/api/accounts/oauth/revoke", request.url.toString())
        val form = request.body as FormBody
        assertEquals(
            mapOf("client_id" to "issued", "token" to "refresh+token=", "token_type_hint" to "refresh_token"),
            (0 until form.size).associate { form.name(it) to form.value(it) }
        )
        assertEquals(listOf(account), cleared)
    }

    @Test fun rejectedRequestKeepsCredentialsWithoutRetry() {
        assertThrows(IOException::class.java) { disconnect(400) }
        assertEquals(1, requests.size)
        assertTrue(cleared.isEmpty())
    }

    @Test fun retriesNetworkAndServerFailures() {
        disconnect(0, 503, 200)
        assertEquals(3, requests.size)
        assertEquals(listOf(account), cleared)
    }

    @Test fun stopsAfterTwoRetriesAndKeepsCredentials() {
        assertThrows(IOException::class.java) { disconnect(503, 503, 503) }
        assertEquals(3, requests.size)
        assertTrue(cleared.isEmpty())
    }
}
