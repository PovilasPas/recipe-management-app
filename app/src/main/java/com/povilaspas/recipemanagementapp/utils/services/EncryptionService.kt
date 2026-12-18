package com.povilaspas.recipemanagementapp.utils.services

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.povilaspas.recipemanagementapp.utils.data.EncryptionError
import com.povilaspas.recipemanagementapp.utils.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class EncryptionService(private val requireUserAuthentication: Boolean = true) {
    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_SIZE = 256
        private const val TAG_LENGTH_BITS = 128
        private const val IV_LENGTH_BYTES = 12
        private const val MIN_ENCRYPTED_DATA_LENGTH_BYTES = IV_LENGTH_BYTES + TAG_LENGTH_BITS / 8

        private val mutex = Mutex()
    }

    private val keyStore by lazy {
        KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }
    }

    private fun getKey(alias: String): SecretKey? {
        return keyStore.getKey(alias, null) as? SecretKey
    }

    private fun createKey(alias: String): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE
        )

        val keySpecification = KeyGenParameterSpec
            .Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(requireUserAuthentication)
            .build()

        keyGenerator.init(keySpecification)

        return keyGenerator.generateKey()
    }

    private suspend fun getOrCreateKey(alias: String): SecretKey {
        mutex.withLock {
            return getKey(alias) ?: createKey(alias)
        }
    }

    suspend fun encrypt(
        data: ByteArray,
        alias: String,
        dispatcher: CoroutineDispatcher = Dispatchers.IO)
    : Result<ByteArray, EncryptionError> {
        return withContext(dispatcher) {
            val cipher = Cipher.getInstance(TRANSFORMATION)

            cipher.init(
                Cipher.ENCRYPT_MODE,
                getOrCreateKey(alias)
            )

            val iv = cipher.iv

            if (iv.size != IV_LENGTH_BYTES) {
                return@withContext Result.Error(EncryptionError.InvalidIvLength)
            }

            val encryptedData = cipher.doFinal(data)
            Result.Success(iv + encryptedData)
        }
    }

    suspend fun decrypt(
        data: ByteArray,
        alias: String,
        dispatcher: CoroutineDispatcher = Dispatchers.IO
    ): Result<ByteArray, EncryptionError> {
        return withContext(dispatcher) {
            if (data.size < MIN_ENCRYPTED_DATA_LENGTH_BYTES) {
                return@withContext Result.Error(EncryptionError.InvalidEncryptedData)
            }

            val iv = data.copyOfRange(0, IV_LENGTH_BYTES)
            val encryptedData = data.copyOfRange(IV_LENGTH_BYTES, data.size)

            val key = getKey(alias) ?: return@withContext Result.Error(EncryptionError.MissingKey)

            val cipher = Cipher.getInstance(TRANSFORMATION)

            cipher.init(
                Cipher.DECRYPT_MODE,
                key,
                GCMParameterSpec(TAG_LENGTH_BITS, iv)
            )

            Result.Success(cipher.doFinal(encryptedData))
        }
    }
}
