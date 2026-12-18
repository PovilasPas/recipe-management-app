package com.povilaspas.recipemanagementapp.data.models

import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum

data class IngredientUnitConversionData(
    val id: Long?,
    val ingredientId: Long,
    val targetDimension: UnitDimensionsEnum,
    val targetUnit: UnitsEnum,
    val targetAmount: Double,
    val sourceDimension: UnitDimensionsEnum,
    val sourceUnit: UnitsEnum,
    val sourceAmount: Double,
    val directFactor: Double,
    val inverseFactor: Double,
    val isDirect: Boolean
)
