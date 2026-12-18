package com.povilaspas.recipemanagementapp.data.models

sealed interface ConversionType {
    data class Valid(val conversion: IngredientUnitConversionData) : ConversionType
    data object Invalid : ConversionType
}