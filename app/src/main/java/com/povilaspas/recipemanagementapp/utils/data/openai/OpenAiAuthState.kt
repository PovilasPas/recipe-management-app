package com.povilaspas.recipemanagementapp.utils.data.openai

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiAuthState(
    val hostId: String? = null,
    val activeClientId: String? = null,
    val accounts: List<OpenAiAccount> = emptyList()
) {
    val connectedAccount: OpenAiAccount?
        get() = accounts.find { it.clientId == activeClientId && it.tokens != null }

    // saveAccount moves the most recently authorized registration to the end.
    val registrationForReconnect: OpenAiAccount?
        get() = accounts.find { it.clientId == activeClientId }
            ?: accounts.lastOrNull()?.takeIf { it.tokens == null }

    fun withoutTokens(clientId: String): OpenAiAuthState = copy(
        activeClientId = activeClientId?.takeUnless { it == clientId },
        accounts = accounts.map { account ->
            if (account.clientId == clientId) account.copy(tokens = null) else account
        }
    )
}
