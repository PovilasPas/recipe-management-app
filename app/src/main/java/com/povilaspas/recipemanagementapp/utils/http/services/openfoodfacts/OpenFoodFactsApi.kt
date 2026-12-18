package com.povilaspas.recipemanagementapp.utils.http.services.openfoodfacts

import com.povilaspas.recipemanagementapp.utils.http.responses.ProductResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsApi {
    @GET("api/v3/product/{barcode}.json")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String
    ): Response<ProductResponseBody>
}