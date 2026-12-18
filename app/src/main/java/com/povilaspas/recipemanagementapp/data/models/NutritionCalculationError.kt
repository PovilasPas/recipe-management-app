package com.povilaspas.recipemanagementapp.data.models

sealed interface NutritionCalculationError {
    data object UnresolvableConversion : NutritionCalculationError
}