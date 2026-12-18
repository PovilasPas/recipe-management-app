package com.povilaspas.recipemanagementapp.utils.http.services.openai

import com.povilaspas.recipemanagementapp.utils.http.configs.OpenAiOAuthConfig
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.*

internal interface OpenAiTokenApi {
    @FormUrlEncoded
    @POST(OpenAiOAuthConfig.TOKEN_ENDPOINT)
    suspend fun exchange(
        @Field("client_id") clientId: String,
        @Field("code") code: String,
        @Field("code_verifier") verifier: String,
        @Field("redirect_uri") redirectUri: String,
        @Field("resource") resource: String = OpenAiOAuthConfig.RESOURCE,
        @Field("grant_type") grant: String = "authorization_code"
    ): ResponseBody

    @FormUrlEncoded
    @POST(OpenAiOAuthConfig.TOKEN_ENDPOINT)
    suspend fun refresh(
        @Field("client_id") clientId: String,
        @Field("refresh_token") refreshToken: String,
        @Field("resource") resource: String = OpenAiOAuthConfig.RESOURCE,
        @Field("grant_type") grant: String = "refresh_token"
    ): ResponseBody

    @FormUrlEncoded
    @POST(OpenAiOAuthConfig.REVOCATION_ENDPOINT)
    suspend fun revoke(
        @Field("client_id") clientId: String,
        @Field("token") refreshToken: String,
        @Field("token_type_hint") tokenType: String = "refresh_token"
    ): Response<Unit>

    @GET("/.well-known/jwks.json")
    suspend fun keys(): ResponseBody

    companion object {
        val instance: OpenAiTokenApi by lazy {
            Retrofit.Builder()
                .baseUrl(OpenAiOAuthConfig.ISSUER + "/")
                .client(OkHttpClient.Builder().followRedirects(false).build())
                .build()
                .create(OpenAiTokenApi::class.java)
        }
    }
}
