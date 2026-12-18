package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiTokenApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException

internal suspend fun revokeSession(
    account: OpenAiAccount,
    api: OpenAiTokenApi,
    clearTokens: suspend (OpenAiAccount) -> Unit
) {
    val tokens = requireNotNull(account.tokens)
    val maxRetries = 2
    for (attempt in 0..maxRetries) {
        val response = try {
            api.revoke(account.clientId, tokens.refreshToken)
        } catch (e: IOException) {
            if (attempt == maxRetries) throw e
            null
        }
        response?.errorBody()?.close()
        if (response?.code() == 200) {
            // Finish local cleanup even if Settings closes after the server confirms.
            withContext(NonCancellable) { clearTokens(account) }
            return
        }
        if (attempt == maxRetries || (response != null && response.code() !in 500..599)) {
            throw IOException("OpenAI did not confirm revocation")
        }
        delay(500L shl attempt)
    }
}
