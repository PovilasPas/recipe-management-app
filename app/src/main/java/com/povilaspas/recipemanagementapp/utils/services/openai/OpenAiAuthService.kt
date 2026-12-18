package com.povilaspas.recipemanagementapp.utils.services.openai

import android.net.Uri
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthorizationError
import com.povilaspas.recipemanagementapp.utils.http.responses.OpenAiAuthorizationResponse
import com.povilaspas.recipemanagementapp.utils.http.responses.OpenAiTokenResponse
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiTokenApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import retrofit2.HttpException
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.http.requests.OpenAiAuthorizationRequest
import com.povilaspas.recipemanagementapp.utils.http.services.openai.OpenAiAuthorizationUrlBuilder
import com.povilaspas.recipemanagementapp.utils.result.Result
import com.povilaspas.recipemanagementapp.utils.services.OAuthCallbackServerRunner
import com.povilaspas.recipemanagementapp.utils.services.OAuthSecurityService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class OpenAiAuthService(
    private val dataStore: OpenAiAuthDataStore,
    private val oAuthSecurityService: OAuthSecurityService,
    private val oAuthCallbackServerRunner: OAuthCallbackServerRunner
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val dataStoreMutex = Mutex()
    }

    private fun generateHostId(): String {
        return "urn:uuid:${UUID.randomUUID()}"
    }

    private suspend fun getOrCreateHostId(): String {
        return dataStoreMutex.withLock {
            dataStore.authState.first().hostId
                ?: generateHostId().also {
                    dataStore.setHostId(it)
                }
        }
    }

    private suspend fun createAuthorizationRequest(
        redirectUri: String,
        account: OpenAiAccount? = null
    ): OpenAiAuthorizationRequest {
        val hostId = getOrCreateHostId()
        val codeVerifier = oAuthSecurityService.generateCodeVerifier()

        return OpenAiAuthorizationRequest(
            hostId = hostId,
            clientId = account?.clientId
                ?: OpenAiOAuthConfig.DYNAMIC_CLIENT_ID,
            redirectUri = redirectUri,
            state = oAuthSecurityService.generateState(),
            nonce = oAuthSecurityService.generateNonce(),
            codeVerifier = codeVerifier,
            codeChallenge = oAuthSecurityService
                .generateCodeChallenge(codeVerifier),
            idTokenHint = account?.tokens?.idToken,
            loginHint = account?.identity?.email
        )
    }

    val connectedAccount: Flow<OpenAiAccount?> = dataStore.authState
        .map { state -> state.connectedAccount }
        .distinctUntilChanged()

    private val sessionMutex = Mutex()

    internal suspend fun inferenceToken(clientId: String): String = sessionMutex.withLock {
        val account = dataStore.authState.first().connectedAccount
        if (account == null || account.clientId != clientId) throw OpenAiSignInRequired()
        val tokens = account.tokens ?: throw OpenAiSignInRequired()
        if (OpenAiOAuthConfig.PLAN_USAGE_SCOPE !in tokens.scopes) throw OpenAiSignInRequired()
        if (tokens.expiresAtEpochMillis > System.currentTimeMillis() + 30_000) {
            return@withLock tokens.accessToken
        }

        // A refresh rotates the credential. Finish saving it even if the photo dialog closes.
        withContext(NonCancellable + Dispatchers.IO) {
            val body = try {
                OpenAiTokenApi.instance.refresh(clientId, tokens.refreshToken)
            } catch (e: HttpException) {
                if (e.code() == 400 || e.code() == 401) throw OpenAiSignInRequired()
                throw e
            }
            val updated = json.decodeFromString<OpenAiTokenResponse>(body.string())
                .tokens(System.currentTimeMillis(), tokens)
            dataStore.saveAccount(account.copy(tokens = updated))
            if (OpenAiOAuthConfig.PLAN_USAGE_SCOPE !in updated.scopes) throw OpenAiSignInRequired()
            updated.accessToken
        }
    }

    suspend fun disconnect(clientId: String) = sessionMutex.withLock {
        val account = dataStore.authState.first().connectedAccount
            ?.takeIf { it.clientId == clientId } ?: return@withLock
        revokeSession(account, OpenAiTokenApi.instance, dataStore::clearAccountTokens)
    }

    suspend fun connect(
        applicationName: String,
        openBrowser: suspend (Uri) -> Unit
    ): Result<OpenAiAccount, OpenAiAuthorizationError> {
        val state = dataStore.authState.first()
        state.connectedAccount?.let { return Result.Success(it) }
        return authorize(applicationName, state.registrationForReconnect, openBrowser)
    }

    suspend fun authorize(
        applicationName: String,
        account: OpenAiAccount? = null,
        openBrowser: suspend (Uri) -> Unit
    ): Result<OpenAiAccount, OpenAiAuthorizationError> {
        val pending = oAuthCallbackServerRunner.withServer(
            callbackPath = OpenAiOAuthConfig.CALLBACK_PATH
        ) { server ->
            val request = createAuthorizationRequest(
                redirectUri = server.redirectUri,
                account = account
            )

            val authorizationUri = OpenAiAuthorizationUrlBuilder.build(
                request = request,
                applicationName = applicationName
            )

            openBrowser(authorizationUri)

            request to server.awaitCallback(request.state)
        }
        val (request, callback) = pending
        val uri = when (callback) {
            is Result.Error -> return Result.Error(OpenAiAuthorizationError.CallbackError(callback.data))
            is Result.Success -> callback.data
        }
        val response = when (val parsed = parseCallback(request, uri::getQueryParameters)) {
            is Result.Error -> return parsed
            is Result.Success -> parsed.data
        }
        val verified = exchange(request, response)
        require(account == null || (
            account.identity.issuer == verified.identity.issuer &&
                account.identity.subject == verified.identity.subject
            ))
        sessionMutex.withLock { dataStore.saveAccount(verified) }
        return Result.Success(verified)
    }

    private suspend fun exchange(
        request: OpenAiAuthorizationRequest,
        response: OpenAiAuthorizationResponse
    ): OpenAiAccount = withContext(Dispatchers.IO) {
        val api = OpenAiTokenApi.instance
        val body = api.exchange(
            clientId = response.clientId,
            code = response.code,
            verifier = request.codeVerifier,
            redirectUri = request.redirectUri
        )
        val receivedAt = System.currentTimeMillis()
        val tokens = json.decodeFromString<OpenAiTokenResponse>(body.string()).tokens(receivedAt)
        val keys = json.parseToJsonElement(api.keys().string()).jsonObject
        val identity = verifyIdToken(
            tokens.idToken, keys, response.clientId, request.nonce,
            System.currentTimeMillis() / 1000
        )
        OpenAiAccount(response.clientId, identity, tokens)
    }
}

internal class OpenAiSignInRequired : Exception()
