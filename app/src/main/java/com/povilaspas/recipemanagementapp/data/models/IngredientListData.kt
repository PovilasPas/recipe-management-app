package com.povilaspas.recipemanagementapp.data.models

data class IngredientListData(
    val ingredient: ExistingIngredientData,
    val isUsedInRecipe: Boolean,
    val image: ExistingImageData?
)