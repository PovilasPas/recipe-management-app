package com.povilaspas.recipemanagementapp.data.models

import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum

data class ExistingIngredientData(
    val id: Long,
    val name: String,
    val dimension: UnitDimensionsEnum,
    val amount: Double,
    val calories: Double,
    val fat: Double,
    val protein: Double,
    val carbohydrates: Double
)
