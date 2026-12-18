package com.povilaspas.recipemanagementapp.data.rows

data class RecipeIngredientDataRow(
    val recipeIngredientId: Long,
    val selectedUnitId: Long,
    val selectedAmount: Double,
    val ingredientId: Long,
    val ingredientName: String,
    val dimensionId: Long,
    val baseAmount: Double,
    val baseCalories: Double,
    val baseFat: Double,
    val baseProtein: Double,
    val baseCarbohydrates: Double
)
