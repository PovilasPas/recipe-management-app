package com.povilaspas.recipemanagementapp.utils.services.openai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.util.Base64

class OpenAiIdTokenTest {
    private val keys = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
    private val publicKey = keys.public as RSAPublicKey
    private fun encode(bytes: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    private val jwks = Json.parseToJsonElement(
        """{"keys":[{"kid":"test","kty":"RSA","n":"${encode(publicKey.modulus.toByteArray())}","e":"AQAB"}]}"""
    ).jsonObject

    private fun sign(issuer: String = "https://auth.openai.com"): String {
        val header = """{"alg":"RS256","kid":"test"}"""
        val claims = """{"iss":"$issuer","sub":"user","aud":"client","nonce":"nonce","exp":100}"""
        val input = encode(header.toByteArray()) + "." + encode(claims.toByteArray())
        val signer = Signature.getInstance("SHA256withRSA")
        signer.initSign(keys.private)
        signer.update(input.toByteArray())
        return "$input.${encode(signer.sign())}"
    }

    @Test fun validatesIdentityAndRejectsTampering() {
        val jwt = sign()
        assertEquals("user", verifyIdToken(jwt, jwks, "client", "nonce", 99).subject)
        val signature = jwt.substringAfterLast('.')
        val changed = (if (signature.first() == 'A') "B" else "A") + signature.drop(1)
        assertThrows(IllegalArgumentException::class.java) {
            verifyIdToken(jwt.replace(signature, changed), jwks, "client", "nonce", 99)
        }
    }

    @Test fun rejectsInvalidClaimsEvenWithValidSignature() {
        val jwt = sign()
        assertThrows(IllegalArgumentException::class.java) { verifyIdToken(jwt, jwks, "client", "nonce", 100) }
        assertThrows(IllegalArgumentException::class.java) { verifyIdToken(jwt, jwks, "other", "nonce", 99) }
        assertThrows(IllegalArgumentException::class.java) { verifyIdToken(jwt, jwks, "client", "wrong", 99) }
        assertThrows(IllegalArgumentException::class.java) {
            verifyIdToken(sign("https://example.org"), jwks, "client", "nonce", 99)
        }
    }
}
