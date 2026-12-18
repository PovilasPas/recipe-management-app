package com.povilaspas.recipemanagementapp.utils.http.responses

data class OpenAiAuthorizationResponse(
    val code: String,
    val clientId: String
) {
    override fun toString(): String = "OpenAiAuthorizationResponse(REDACTED)"
}
