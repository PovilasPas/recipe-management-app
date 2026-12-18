package com.povilaspas.recipemanagementapp.utils.data.openai

import com.povilaspas.recipemanagementapp.utils.data.OAuthCallbackError

sealed interface OpenAiAuthorizationError {

    data object InvalidState : OpenAiAuthorizationError

    data object MissingAuthorizationCode : OpenAiAuthorizationError

    data object MissingClientId : OpenAiAuthorizationError

    data object InvalidClientId : OpenAiAuthorizationError

    data object ClientIdMismatch : OpenAiAuthorizationError

    data object MalformedResponse : OpenAiAuthorizationError

    data class OAuthError(
        val code: String,
        val description: String?
    ) : OpenAiAuthorizationError

    data class CallbackError(
        val error: OAuthCallbackError
    ) : OpenAiAuthorizationError
}