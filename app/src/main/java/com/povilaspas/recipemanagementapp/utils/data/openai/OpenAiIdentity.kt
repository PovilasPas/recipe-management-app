package com.povilaspas.recipemanagementapp.utils.data.openai

import kotlinx.serialization.Serializable

@Serializable
data class OpenAiIdentity(
    val issuer: String,
    val subject: String,
    val email: String? = null
)
