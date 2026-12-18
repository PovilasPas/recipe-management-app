package com.povilaspas.recipemanagementapp.utils.services.openai

import com.povilaspas.recipemanagementapp.utils.data.openai.OpenAiIdentity
import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import kotlinx.serialization.json.*
import okio.ByteString.Companion.decodeBase64
import java.math.BigInteger
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.RSAPublicKeySpec

private fun String.decodeUrl(): ByteArray {
    require(matches(Regex("[A-Za-z0-9_-]+")))
    return requireNotNull(decodeBase64()).toByteArray()
}

private fun JsonObject.string(name: String): String =
    requireNotNull(get(name)?.jsonPrimitive?.takeIf { it.isString && it.content.isNotBlank() }).content

internal fun verifyIdToken(
    token: String,
    jwks: JsonObject,
    clientId: String,
    nonce: String,
    nowSeconds: Long
): OpenAiIdentity {
    val parts = token.split('.')
    require(parts.size == 3)
    val (header, payload, signature) = parts
    val metadata = Json.parseToJsonElement(header.decodeUrl().decodeToString()).jsonObject
    require(metadata.string("alg") == "RS256" && "crit" !in metadata)
    val kid = metadata.string("kid")
    val key = jwks.getValue("keys").jsonArray.map { it.jsonObject }.single {
        it["kid"] == JsonPrimitive(kid)
    }
    require(key.string("kty") == "RSA")
    require("use" !in key || key.string("use") == "sig")
    require("alg" !in key || key.string("alg") == "RS256")
    val spec = RSAPublicKeySpec(
        BigInteger(1, key.string("n").decodeUrl()),
        BigInteger(1, key.string("e").decodeUrl())
    )
    val verifier = Signature.getInstance("SHA256withRSA")
    verifier.initVerify(KeyFactory.getInstance("RSA").generatePublic(spec))
    verifier.update("$header.$payload".encodeToByteArray())
    require(verifier.verify(signature.decodeUrl()))

    val claims = Json.parseToJsonElement(payload.decodeUrl().decodeToString()).jsonObject
    require(claims.string("iss") == OpenAiOAuthConfig.ISSUER)
    require(claims.string("nonce") == nonce)
    val audience = JsonPrimitive(clientId)
    val aud = claims["aud"]
    require(aud == audience || (aud is JsonArray && audience in aud &&
        (aud.size == 1 || claims["azp"] == audience)))
    require("azp" !in claims || claims["azp"] == audience)
    require(claims.getValue("exp").jsonPrimitive.long > nowSeconds)
    require("nbf" !in claims || claims.getValue("nbf").jsonPrimitive.long <= nowSeconds)
    return OpenAiIdentity(
        issuer = OpenAiOAuthConfig.ISSUER,
        subject = claims.string("sub"),
        email = claims["email"]?.jsonPrimitive?.contentOrNull
    )
}
