package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthorizationError as Error
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.http.requests.OpenAiAuthorizationRequest
import com.povilaspas.recipemanagementapp.utils.http.responses.OpenAiAuthorizationResponse
import com.povilaspas.recipemanagementapp.utils.result.Result

internal fun parseCallback(
    request: OpenAiAuthorizationRequest,
    values: (String) -> List<String>
): Result<OpenAiAuthorizationResponse, Error> {
    if (values("state").singleOrNull() != request.state) return Result.Error(Error.InvalidState)
    val issuer = values("iss")
    if (issuer.isNotEmpty() && issuer.singleOrNull() != OpenAiOAuthConfig.ISSUER) {
        return Result.Error(Error.MalformedResponse)
    }
    val errors = values("error")
    if (errors.isNotEmpty()) {
        val error = errors.singleOrNull() ?: return Result.Error(Error.MalformedResponse)
        return Result.Error(Error.OAuthError(error, values("error_description").singleOrNull()))
    }

    val code = values("code").singleOrNull()?.takeIf { it.isNotBlank() }
        ?: return Result.Error(Error.MissingAuthorizationCode)
    val ids = values("client_id")
    val registering = request.clientId == OpenAiOAuthConfig.DYNAMIC_CLIENT_ID
    val clientId = when {
        ids.size > 1 -> return Result.Error(Error.MalformedResponse)
        ids.isNotEmpty() -> ids.single()
        registering -> return Result.Error(Error.MissingClientId)
        else -> request.clientId
    }
    if (clientId == OpenAiOAuthConfig.DYNAMIC_CLIENT_ID ||
        clientId.isEmpty() || clientId.any { it !in '!'..'~' }
    ) return Result.Error(Error.InvalidClientId)
    if (!registering && clientId != request.clientId) return Result.Error(Error.ClientIdMismatch)
    return Result.Success(OpenAiAuthorizationResponse(code, clientId))
}
