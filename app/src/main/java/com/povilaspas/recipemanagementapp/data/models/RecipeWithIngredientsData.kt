package com.povilaspas.recipemanagementapp.data.models

data class RecipeWithIngredientsData(
    val id: Long?,
    val name: String,
    val ingredients: List<RecipeIngredientWithConversionData>,
    val image: ImageData? = null
)
