package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAccount
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiAuthState
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiIdentity
import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenAiAuthStateTest {
    private val account = OpenAiAccount(
        clientId = "current",
        identity = OpenAiIdentity("issuer", "subject"),
        tokens = OpenAiTokens("access", "refresh", "id", "Bearer", emptySet(), 3600, 0)
    )
    private val other = account.copy(clientId = "other")
    private val connected = OpenAiAuthState("host", account.clientId, listOf(other, account))

    @Test fun connectionRequiresAnActiveRegistrationWithTokens() {
        assertNull(OpenAiAuthState().connectedAccount)
        assertNull(connected.copy(activeClientId = "missing").connectedAccount)
        assertNull(connected.copy(activeClientId = null).connectedAccount)
        assertNull(connected.copy(accounts = listOf(account.copy(tokens = null))).connectedAccount)
        assertEquals(account, connected.connectedAccount)
    }

    @Test fun disconnectPreservesRegistrationAndOtherAccounts() {
        val disconnected = connected.withoutTokens(account.clientId)
        assertNull(disconnected.connectedAccount)
        assertNull(disconnected.activeClientId)
        assertEquals("host", disconnected.hostId)
        assertEquals(listOf(other, account.copy(tokens = null)), disconnected.accounts)
        assertEquals(account.copy(tokens = null), disconnected.registrationForReconnect)
    }

    @Test fun clearingAnotherAccountKeepsCurrentConnection() {
        assertEquals(account, connected.withoutTokens(other.clientId).connectedAccount)
    }
}
