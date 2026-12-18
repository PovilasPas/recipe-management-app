package com.povilaspas.recipemanagementapp.utils.data.openai

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiTokens(
    val accessToken: String,
    val refreshToken: String,
    val idToken: String,
    val tokenType: String,
    val scopes: Set<String>,
    val expiresInSeconds: Long,
    val savedAtEpochMillis: Long
) {
    val expiresAtEpochMillis: Long
        get() = savedAtEpochMillis +
                expiresInSeconds * 1000L

    override fun toString(): String = "OpenAiTokens(REDACTED)"
}