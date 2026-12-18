package com.povilaspas.recipemanagementapp.data.models

import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum

data class RecipeIngredientData(
    val id: Long?,
    val units: UnitsEnum,
    val amount: Double,
    val ingredient: ExistingIngredientData
)
