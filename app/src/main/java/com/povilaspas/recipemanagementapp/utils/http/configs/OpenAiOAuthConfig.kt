package com.povilaspas.recipemanagementapp.utils.http.configs

object OpenAiOAuthConfig {

    const val AUTHORIZATION_ENDPOINT =
        "https://auth.openai.com/api/accounts/authorize"

    const val TOKEN_ENDPOINT =
        "https://auth.openai.com/api/accounts/oauth/token"

    const val REVOCATION_ENDPOINT =
        "https://auth.openai.com/api/accounts/oauth/revoke"

    const val RESOURCE =
        "https://api.openai.com/v1"

    const val ISSUER =
        "https://auth.openai.com"

    const val DYNAMIC_CLIENT_ID =
        "dynamic_agent_client"

    const val CODE_CHALLENGE_METHOD = "S256"

    const val RESPONSE_TYPE = "code"

    const val CALLBACK_HOST = "127.0.0.1"

    const val CALLBACK_PATH = "/auth/callback"

    const val PLAN_USAGE_SCOPE =
        "chatgpt.tokens.use.direct"

    val scopes: Set<String> = setOf(
        "openid",
        "profile",
        "email",
        "offline_access",
        "resource.invoke",
        PLAN_USAGE_SCOPE
    )
}
