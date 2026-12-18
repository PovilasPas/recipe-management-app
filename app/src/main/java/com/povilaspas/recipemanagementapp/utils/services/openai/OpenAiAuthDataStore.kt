package com.povilaspas.recipemanagementapp.utils.services.openai

import android.content.Context
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthState
import com.povilaspas.recipemanagementapp.utils.services.EncryptedJsonSerializer
import com.povilaspas.recipemanagementapp.utils.services.EncryptionService
import kotlinx.coroutines.flow.Flow
import java.io.File

class OpenAiAuthDataStore(
    context: Context,
    encryptionService: EncryptionService
) {
    companion object {
        private const val FILE_NAME = "openai_auth.enc"
        private const val KEY_ALIAS = "openai_auth_key"
    }

    private val dataStore: DataStore<OpenAiAuthState> =
        DataStoreFactory.create(
            serializer = EncryptedJsonSerializer(
                defaultValue = OpenAiAuthState(),
                serializer = OpenAiAuthState.serializer(),
                encryptionService = encryptionService,
                keyAlias = KEY_ALIAS
            ),
            produceFile = {
                File(
                    context.noBackupFilesDir,
                    FILE_NAME
                )
            }
        )

    val authState: Flow<OpenAiAuthState> = dataStore.data

    suspend fun setHostId(hostId: String) {
        dataStore.updateData {
            it.copy(hostId = hostId)
        }
    }

    suspend fun saveAccount(account: OpenAiAccount) {
        dataStore.updateData { current ->
            val previous = current.accounts.find { it.clientId == account.clientId }
            require(previous == null || (
                previous.identity.issuer == account.identity.issuer &&
                    previous.identity.subject == account.identity.subject
                ))
            current.copy(
                activeClientId = account.clientId,
                accounts = current.accounts.filterNot { it.clientId == account.clientId } + account
            )
        }
    }

    suspend fun clearAccountTokens(revoked: OpenAiAccount) {
        dataStore.updateData { current ->
            // A newer sign-in may have replaced this session during revocation.
            if (revoked in current.accounts) current.withoutTokens(revoked.clientId) else current
        }
    }
}
