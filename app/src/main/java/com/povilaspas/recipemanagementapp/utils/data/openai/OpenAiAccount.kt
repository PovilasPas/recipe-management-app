package com.povilaspas.recipemanagementapp.utils.data.openai

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiAccount(
    val clientId: String,
    val identity: OpenAiIdentity,
    val tokens: OpenAiTokens? = null
)