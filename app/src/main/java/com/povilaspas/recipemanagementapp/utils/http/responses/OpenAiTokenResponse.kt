package com.povilaspas.recipemanagementapp.utils.http.responses

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiTokens
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class OpenAiTokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("id_token") val idToken: String? = null,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Long,
    val scope: String? = null
) {
    fun tokens(receivedAt: Long, previous: OpenAiTokens? = null): OpenAiTokens {
        val verifiedHint = previous?.idToken ?: requireNotNull(idToken)
        val granted = scope?.split(" ")?.filter(String::isNotBlank)?.toSet()
            ?: requireNotNull(previous).scopes
        require(accessToken.isNotBlank() && refreshToken.isNotBlank() && verifiedHint.isNotBlank())
        require(tokenType.equals("Bearer", ignoreCase = true))
        require(expiresIn in 1..(Long.MAX_VALUE - receivedAt) / 1000)
        return OpenAiTokens(
            accessToken, refreshToken, verifiedHint, tokenType,
            granted, expiresIn, receivedAt
        )
    }
}
