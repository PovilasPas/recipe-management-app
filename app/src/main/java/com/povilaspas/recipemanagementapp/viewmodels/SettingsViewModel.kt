package com.povilaspas.recipemanagementapp.viewmodels

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.povilaspas.recipemanagementapp.MainApplication
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthorizationError
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import com.povilaspas.recipemanagementapp.utils.result.Result
import com.povilaspas.recipemanagementapp.utils.services.openai.OpenAiAuthService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

data class SignInState(
    val loading: Boolean = true,
    val pending: Boolean = false,
    val disconnecting: Boolean = false,
    val readFailed: Boolean = false,
    val connectedClientId: String? = null,
    val accountLabel: String? = null,
    val error: String? = null
)

class SettingsViewModel(private val auth: OpenAiAuthService) : ViewModel() {
    private val state = MutableStateFlow(SignInState())
    val signInState = state.asStateFlow()
    private var attempt: Job? = null

    init {
        observeAccount()
    }

    fun retryLoading() {
        if (state.value.readFailed) observeAccount()
    }

    private fun observeAccount() {
        state.value = SignInState()
        viewModelScope.launch {
            auth.connectedAccount
                .catch {
                    state.value = SignInState(
                        loading = false,
                        readFailed = true,
                        error = "Could not read the saved account."
                    )
                }
                .collect { account ->
                    state.update {
                        it.copy(
                            loading = false,
                            connectedClientId = account?.clientId,
                            accountLabel = account?.label(),
                            error = null
                        )
                    }
                }
        }
    }

    private fun OpenAiAccount.label(): String {
        val name = identity.email ?: "ChatGPT account"
        return if (tokens?.scopes?.contains(OpenAiOAuthConfig.PLAN_USAGE_SCOPE) == true) {
            "Connected to $name"
        } else {
            "Signed in to $name. ChatGPT plan access was not granted."
        }
    }

    fun disconnect() {
        val current = state.value
        val clientId = current.connectedClientId ?: return
        if (current.pending || current.disconnecting) return
        state.value = current.copy(disconnecting = true, error = null)
        viewModelScope.launch {
            try {
                auth.disconnect(clientId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                state.update { it.copy(error = "Could not disconnect from OpenAI. Try again.") }
            } finally {
                state.update { it.copy(disconnecting = false) }
            }
        }
    }

    fun signIn(appName: String, openBrowser: (Uri) -> Unit) {
        val current = state.value
        if (current.loading || current.readFailed || current.pending ||
            current.disconnecting || current.connectedClientId != null
        ) return
        state.value = state.value.copy(pending = true, error = null)
        attempt = viewModelScope.launch {
            try {
                when (val result = auth.connect(appName, openBrowser)) {
                    is Result.Success -> Unit
                    is Result.Error -> {
                        val error = result.data
                        val message = when {
                            error is OpenAiAuthorizationError.CallbackError -> "Sign-in timed out. Try again."
                            error is OpenAiAuthorizationError.OAuthError && error.code == "access_denied" ->
                                "Sign-in was declined."
                            else -> "ChatGPT sign-in failed. Try again."
                        }
                        state.value = state.value.copy(error = message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: ActivityNotFoundException) {
                state.value = state.value.copy(error = "Install a browser to sign in.")
            } catch (_: Exception) {
                state.value = state.value.copy(error = "Could not complete ChatGPT sign-in. Try again.")
            } finally {
                state.value = state.value.copy(pending = false)
            }
        }
    }

    fun cancelSignIn() {
        attempt?.cancel()
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MainApplication
                SettingsViewModel(app.openAiAuthService)
            }
        }
    }
}
