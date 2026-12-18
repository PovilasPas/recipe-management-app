package com.povilaspas.recipemanagementapp.utils.http.services.openai

import android.net.Uri
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.http.requests.OpenAiAuthorizationRequest
import androidx.core.net.toUri

object OpenAiAuthorizationUrlBuilder {
    fun build(request: OpenAiAuthorizationRequest, applicationName: String): Uri {
        return OpenAiOAuthConfig.AUTHORIZATION_ENDPOINT.toUri()
            .buildUpon()
            .appendQueryParameter(
                "client_id",
                request.clientId
            )
            .appendQueryParameter(
                "ext_agent_host_id",
                request.hostId
            )
            .appendQueryParameter(
                "response_type",
                OpenAiOAuthConfig.RESPONSE_TYPE
            )
            .appendQueryParameter(
                "redirect_uri",
                request.redirectUri
            )
            .appendQueryParameter(
                "scope",
                OpenAiOAuthConfig.scopes.joinToString(" ")
            )
            .appendQueryParameter(
                "resource",
                OpenAiOAuthConfig.RESOURCE
            )
            .appendQueryParameter(
                "state",
                request.state
            )
            .appendQueryParameter(
                "nonce",
                request.nonce
            )
            .appendQueryParameter(
                "code_challenge",
                request.codeChallenge
            )
            .appendQueryParameter(
                "code_challenge_method",
                OpenAiOAuthConfig.CODE_CHALLENGE_METHOD
            )
            .apply {
                if (
                    request.clientId ==
                    OpenAiOAuthConfig.DYNAMIC_CLIENT_ID
                ) {
                    appendQueryParameter(
                        "agent_name_hint",
                        applicationName
                    )
                } else {
                    request.idTokenHint?.let {
                        appendQueryParameter(
                            "id_token_hint",
                            it
                        )
                    }

                    request.loginHint?.let {
                        appendQueryParameter(
                            "login_hint",
                            it
                        )
                    }
                }
            }
            .build()
    }
}