package com.povilaspas.recipemanagementapp.utils.services

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.povilaspas.recipemanagementapp.utils.data.EncryptionError
import com.povilaspas.recipemanagementapp.utils.result.Result
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import androidx.datastore.core.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.crypto.AEADBadTagException

class EncryptedJsonSerializer<T : Any>(
    override val defaultValue: T,
    private val serializer: KSerializer<T>,
    private val encryptionService: EncryptionService,
    private val keyAlias: String,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
) : Serializer<T> {
    override suspend fun readFrom(
        input: InputStream
    ): T {
        val encryptedData = input.readBytes()

        val decryptedData = try {
            when (
                val result = encryptionService.decrypt(
                    data = encryptedData,
                    alias = keyAlias
                )
            ) {
                is Result.Success -> result.data
                is Result.Error -> {
                    when (result.data) {
                        EncryptionError.InvalidEncryptedData ->
                            throw CorruptionException(
                                "Invalid encrypted data"
                            )

                        else -> throw IOException(
                            "Decryption failed: ${result.data}"
                        )
                    }
                }
            }
        } catch (e: AEADBadTagException) {
            throw CorruptionException(
                "Encrypted data failed integrity verification",
                e
            )
        }

        return try {
            json.decodeFromString(
                serializer,
                decryptedData.decodeToString()
            )
        } catch (e: SerializationException) {
            throw CorruptionException(
                "Unable to deserialize JSON",
                e
            )
        } finally {
            decryptedData.fill(0)
        }
    }

    override suspend fun writeTo(
        t: T,
        output: OutputStream
    ) {
        val jsonData = json
            .encodeToString(serializer, t)
            .encodeToByteArray()

        try {
            when (
                val result = encryptionService.encrypt(
                    data = jsonData,
                    alias = keyAlias
                )
            ) {
                is Result.Success -> {
                    output.write(result.data)
                }

                is Result.Error -> {
                    throw IOException(
                        "Encryption failed: ${result.data}"
                    )
                }
            }
        } finally {
            jsonData.fill(0)
        }
    }
}