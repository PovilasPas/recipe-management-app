package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthorizationError as Error
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.http.requests.OpenAiAuthorizationRequest
import com.povilaspas.recipemanagementapp.utils.http.responses.OpenAiAuthorizationResponse
import com.povilaspas.recipemanagementapp.utils.result.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenAiCallbackTest {
    private val request = OpenAiAuthorizationRequest(
        "host", OpenAiOAuthConfig.DYNAMIC_CLIENT_ID, "redirect", "state", "nonce", "verifier", "challenge"
    )

    private fun parse(
        client: String = request.clientId,
        ids: List<String> = emptyList(),
        states: List<String> = listOf("state"),
        errors: List<String> = emptyList(),
        codes: List<String> = listOf("code")
    ) = parseCallback(request.copy(clientId = client)) {
        when (it) {
            "state" -> states
            "client_id" -> ids
            "error" -> errors
            "code" -> codes
            else -> emptyList()
        }
    }

    @Test fun registrationRequiresAnIssuedId() {
        assertEquals(Result.Error(Error.MissingClientId), parse())
        assertEquals(Result.Error(Error.InvalidClientId), parse(ids = listOf(request.clientId)))
        assertEquals(Result.Success(OpenAiAuthorizationResponse("code", "issued")), parse(ids = listOf("issued")))
    }

    @Test fun returningAccountKeepsItsClientId() {
        assertEquals(Result.Success(OpenAiAuthorizationResponse("code", "issued")), parse("issued"))
        assertEquals(Result.Error(Error.ClientIdMismatch), parse("issued", listOf("another")))
    }

    @Test fun stateAndDenialTakePrecedenceOverCode() {
        val denial = listOf("access_denied")
        assertEquals(Result.Error(Error.InvalidState), parse(states = listOf("wrong"), errors = denial))
        assertEquals(Result.Error(Error.OAuthError("access_denied", null)), parse(errors = denial))
    }

    @Test fun rejectsAmbiguousParameters() {
        assertEquals(Result.Error(Error.InvalidState), parse(states = listOf("state", "state")))
        assertEquals(Result.Error(Error.MalformedResponse), parse(ids = listOf("a", "b")))
        assertEquals(Result.Error(Error.MissingAuthorizationCode), parse(codes = listOf("a", "b")))
    }
}
