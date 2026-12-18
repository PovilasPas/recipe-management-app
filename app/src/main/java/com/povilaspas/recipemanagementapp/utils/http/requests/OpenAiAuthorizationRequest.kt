package com.povilaspas.recipemanagementapp.utils.http.requests

data class OpenAiAuthorizationRequest(
    val hostId: String,
    val clientId: String,
    val redirectUri: String,
    val state: String,
    val nonce: String,
    val codeVerifier: String,
    val codeChallenge: String,
    val idTokenHint: String? = null,
    val loginHint: String? = null
) {
    override fun toString(): String =
        "OpenAiAuthorizationRequest(REDACTED)"
}