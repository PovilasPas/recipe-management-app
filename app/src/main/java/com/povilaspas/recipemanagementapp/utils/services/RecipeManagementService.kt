package com.povilaspas.recipemanagementapp.utils.services

import androidx.room.Transaction
import com.povilaspas.recipemanagementapp.data.repositories.ImageRepository
import com.povilaspas.recipemanagementapp.data.models.ConversionType
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData
import com.povilaspas.recipemanagementapp.data.models.RecipeData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientWithConversionData
import com.povilaspas.recipemanagementapp.data.models.RecipeWithIngredientsData
import com.povilaspas.recipemanagementapp.data.repositories.IngredientUnitConversionRepository
import com.povilaspas.recipemanagementapp.data.repositories.RecipeIngredientRepository
import com.povilaspas.recipemanagementapp.data.repositories.RecipeRepository

class RecipeManagementService(
    private val imageRepository: ImageRepository,
    private val recipeRepository: RecipeRepository,
    private val recipeIngredientRepository: RecipeIngredientRepository,
    private val conversionRepository: IngredientUnitConversionRepository,
    private val conversionResolutionService: ConversionResolutionService
) {

    @Transaction
    suspend fun getRecipeWithIngredients(id: Long): RecipeWithIngredientsData? {
        val recipe = recipeRepository.getById(id) ?: return null

        val conversions = conversionRepository
            .getForRecipe(id)
            .groupBy { it.ingredientId }
            .mapValues { (_, value) -> conversionResolutionService.resolveAllConversions(value) }

        val ingredients = recipeIngredientRepository
            .getForRecipe(id)
            .map { ingredient ->
                buildRecipeIngredientWithConversion(
                    ingredient,
                    conversions[ingredient.ingredient.id].orEmpty()
                )
            }

        return RecipeWithIngredientsData(
            id = recipe.id,
            name = recipe.name,
            image = imageRepository.getForRecipe(id),
            ingredients = ingredients
        )
    }

    @Transaction
    suspend fun insertRecipeWithIngredients(data: RecipeWithIngredientsData) {
        val recipeId = recipeRepository.insert(RecipeData(id = data.id, name = data.name))

        imageRepository.saveForRecipe(recipeId, null, data.image)

        val ingredients = data.ingredients.map { it.recipeIngredient }

        recipeIngredientRepository.saveRecipeIngredients(
            recipeId = recipeId,
            oldIngredients = listOf(),
            newIngredients = ingredients
        )
    }

    @Transaction
    suspend fun updateRecipeWithIngredients(recipeId: Long, data: RecipeWithIngredientsData) {
        recipeRepository.update(recipeId, RecipeData(id = data.id, data.name))

        val oldImage = imageRepository.getForRecipe(recipeId)
        imageRepository.saveForRecipe(recipeId, oldImage, data.image)

        val oldIngredients = recipeIngredientRepository.getForRecipe(recipeId)
        val newIngredients = data.ingredients.map { it.recipeIngredient }

        recipeIngredientRepository.saveRecipeIngredients(
            recipeId = recipeId,
            oldIngredients = oldIngredients,
            newIngredients = newIngredients
        )
    }

    fun buildRecipeIngredientWithConversion(
        ingredient: RecipeIngredientData,
        conversions: List<IngredientUnitConversionData>
    ): RecipeIngredientWithConversionData {
        val resolvedConversion = when {
            ingredient.units.dimension == ingredient.ingredient.dimension -> ConversionType
                .Valid(
                    IngredientUnitConversionData(
                        id = null,
                        ingredientId = ingredient.ingredient.id,
                        targetDimension = ingredient.units.dimension,
                        targetUnit = ingredient.units,
                        targetAmount = 1.0,
                        sourceDimension = ingredient.ingredient.dimension,
                        sourceUnit = ingredient.ingredient.dimension.baseUnit,
                        sourceAmount = 1.0,
                        directFactor = 1.0,
                        inverseFactor = 1.0,
                        isDirect = false
                    )
                )
            else -> conversions
                .firstOrNull { conversion ->
                    ingredient.units.dimension == conversion.sourceDimension
                    && ingredient.ingredient.dimension == conversion.targetDimension
                    || ingredient.units.dimension == conversion.targetDimension
                    && ingredient.ingredient.dimension == conversion.sourceDimension
                }
                ?.let { ConversionType.Valid(it) }
                ?: ConversionType.Invalid
        }

        return RecipeIngredientWithConversionData(
            recipeIngredient = ingredient,
            conversion = resolvedConversion
        )
    }
}