package com.povilaspas.recipemanagementapp.utils.services

import com.povilaspas.recipemanagementapp.data.models.ConversionType
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData
import com.povilaspas.recipemanagementapp.data.models.NutritionCalculationError
import com.povilaspas.recipemanagementapp.data.models.NutritionCalculationResult
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.utils.result.Result

class RecipeNutritionCalculationService {
    fun calculateForIngredients(
        ingredients: List<RecipeIngredientWithConversionData>
    ): Result<NutritionCalculationResult, NutritionCalculationError> {
        var totalResult = NutritionCalculationResult()

        for (ingredient in ingredients) {
            when (val ingredientResult = calculateForIngredient(ingredient)) {
                is Result.Success -> totalResult = NutritionCalculationResult(
                    calories = totalResult.calories + ingredientResult.data.calories,
                    protein = totalResult.protein + ingredientResult.data.protein,
                    carbohydrates = totalResult.carbohydrates + ingredientResult.data.carbohydrates,
                    fat = totalResult.fat + ingredientResult.data.fat
                )
                is Result.Error -> return Result.Error(NutritionCalculationError.UnresolvableConversion)
            }
        }

        return Result.Success(totalResult)
    }

    fun calculateForIngredient(
        ingredient: RecipeIngredientWithConversionData
    ): Result<NutritionCalculationResult, NutritionCalculationError> {
        val ingredientData = ingredient.recipeIngredient
        val conversionFactor = when (val conversionType = ingredient.conversion) {
            is ConversionType.Valid -> resolveConversionFactor(ingredientData, conversionType.conversion)
            is ConversionType.Invalid -> null
        }

        if (conversionFactor == null) {
            return Result.Error(NutritionCalculationError.UnresolvableConversion)
        }

        val nutritionFactor = (
            ingredientData.amount
            * ingredientData.units.baseFactor
            * conversionFactor
            / ingredientData.ingredient.amount
        )

        return Result.Success(
            NutritionCalculationResult(
                calories = ingredientData.ingredient.calories * nutritionFactor,
                protein = ingredientData.ingredient.protein * nutritionFactor,
                carbohydrates = ingredientData.ingredient.carbohydrates * nutritionFactor,
                fat = ingredientData.ingredient.fat * nutritionFactor
            )
        )
    }

    private fun resolveConversionFactor(
        ingredient: RecipeIngredientData,
        conversion: IngredientUnitConversionData
    ): Double {
        if (
            ingredient.units.dimension == conversion.sourceDimension
            && ingredient.ingredient.dimension == conversion.targetDimension
        ) {
            return conversion.directFactor
        }

        return conversion.inverseFactor
    }
}