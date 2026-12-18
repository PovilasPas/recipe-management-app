package com.povilaspas.recipemanagementapp.utils.data

data class OAuthCredentials(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val tokenType: String = "Bearer",
    val expiresAt: Long = 0L,
    val scope: String = ""
) {
    override fun toString(): String = "OAuthCredentials(REDACTED)"
}
