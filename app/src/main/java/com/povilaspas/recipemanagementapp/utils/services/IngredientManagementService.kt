package com.povilaspas.recipemanagementapp.utils.services

import androidx.room.Transaction
import com.povilaspas.recipemanagementapp.data.models.IngredientWithImageData
import com.povilaspas.recipemanagementapp.data.repositories.ImageRepository
import com.povilaspas.recipemanagementapp.data.repositories.IngredientRepository

class IngredientManagementService(
    private val imageRepository: ImageRepository,
    private val ingredientRepository: IngredientRepository,
) {
    @Transaction
    suspend fun getById(ingredientId: Long): IngredientWithImageData? {
        val ingredient = ingredientRepository.getById(ingredientId) ?: return null
        val image = imageRepository.getForIngredient(ingredientId)

        return IngredientWithImageData(
            ingredient = ingredient,
            image = image
        )
    }

    @Transaction
    suspend fun insert(data: IngredientWithImageData) {
        val ingredientId = ingredientRepository.insert(data.ingredient)

        imageRepository.saveForIngredient(ingredientId, null, data.image)
    }

    @Transaction
    suspend fun update(ingredientId: Long, data: IngredientWithImageData) {
        ingredientRepository.update(ingredientId, data.ingredient)

        val oldImageData = imageRepository.getForIngredient(ingredientId)
        imageRepository.saveForIngredient(ingredientId, oldImageData, data.image)
    }
}