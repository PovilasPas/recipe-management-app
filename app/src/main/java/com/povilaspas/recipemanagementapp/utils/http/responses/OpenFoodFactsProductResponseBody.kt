package com.povilaspas.recipemanagementapp.utils.http.responses

import com.google.gson.annotations.SerializedName

data class ProductResponseBody(
    val status: String?,
    val product: Product?,
    val result: ProductResult?
)

data class Product(
    @SerializedName("product_name")
    val productName: String?,
    val nutriments: Nutriments?
)

data class Nutriments(
    @SerializedName("energy-kcal_100g")
    val calories: Double?,
    @SerializedName("fat_100g")
    val fat: Double?,
    @SerializedName("carbohydrates_100g")
    val carbohydrates: Double?,
    @SerializedName("proteins_100g")
    val protein: Double?
)

data class ProductResult(
    val id: String?,
    val name: String?,
    @SerializedName("lc_name")
    val localizedName: String?
)