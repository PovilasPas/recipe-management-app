package com.povilaspas.recipemanagementapp.utils.http.services.openfoodfacts

import android.content.Context
import com.example.recipemanagementapp.BuildConfig
import com.povilaspas.recipemanagementapp.utils.http.UserAgentFactory
import com.povilaspas.recipemanagementapp.utils.http.responses.ErrorResponseBody
import com.povilaspas.recipemanagementapp.utils.http.responses.ProductResponseBody
import com.povilaspas.recipemanagementapp.utils.result.Result
import kotlinx.coroutines.CancellationException
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okio.IOException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class OpenFoodFactsService(context: Context) {
    private val client by lazy {
        val userAgent = UserAgentFactory.create(context)

        OkHttpClient
            .Builder()
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                requestBuilder.header("User-Agent", userAgent)

                if (
                    BuildConfig.OPEN_FOOD_FACTS_USERNAME.isNotEmpty()
                    && BuildConfig.OPEN_FOOD_FACTS_PASSWORD.isNotEmpty()
                ) {
                    val credentials = Credentials.basic(
                        BuildConfig.OPEN_FOOD_FACTS_USERNAME,
                        BuildConfig.OPEN_FOOD_FACTS_PASSWORD
                    )

                    requestBuilder.header("Authorization", credentials)
                }

                chain.proceed(requestBuilder.build())
            }
            .build()
    }

    private val api by lazy {
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.OPEN_FOOD_FACTS_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    suspend fun getProductByBarcode(
        barcode: String
    ): Result<ProductResponseBody?, ErrorResponseBody> {
        return try {
            val response = api.getProductByBarcode(barcode, "product_name,nutriments")

            when {
                response.isSuccessful -> Result.Success(response.body())
                else -> Result.Error(
                    ErrorResponseBody.StatusError(
                        message = response.errorBody()?.string() ?: "",
                        code = response.code()
                    )
                )
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.Error(ErrorResponseBody.NetworkError())
        } catch (e: Exception) {
            Result.Error(ErrorResponseBody.GenericError())
        }
    }
}