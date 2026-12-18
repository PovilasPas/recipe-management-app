package com.povilaspas.recipemanagementapp.utils.services

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

class OAuthSecurityService(
    private val secureRandom: SecureRandom
) {
    companion object {
        private const val RANDOM_BYTES_LENGTH = 32
        private const val HASH_ALGORITHM = "SHA-256"
        private const val BASE64_FLAGS = Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
    }

    private fun encodeBase64Url(data: ByteArray): String {
        return Base64.encodeToString(data, BASE64_FLAGS)
    }

    private fun generateRandomValue(): String {
        val bytes = ByteArray(RANDOM_BYTES_LENGTH)

        secureRandom.nextBytes(bytes)

        return encodeBase64Url(bytes)
    }

    fun generateState(): String {
        return generateRandomValue()
    }

    fun generateNonce(): String {
        return generateRandomValue()
    }

    fun generateCodeVerifier(): String {
        return generateRandomValue()
    }

    fun generateCodeChallenge(codeVerifier: String): String {
        val digest = MessageDigest
            .getInstance(HASH_ALGORITHM)
            .digest(codeVerifier.encodeToByteArray())

        return encodeBase64Url(digest)
    }
}