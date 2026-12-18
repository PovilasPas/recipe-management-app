package com.povilaspas.recipemanagementapp.data.repositories

import androidx.room.Transaction
import com.povilaspas.recipemanagementapp.data.db.dao.RecipeIngredientDao
import com.povilaspas.recipemanagementapp.data.db.entities.RecipeIngredient
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData

class RecipeIngredientRepository(
    private val recipeIngredientDao: RecipeIngredientDao
) {
    suspend fun getForRecipe(recipeId: Long): List<RecipeIngredientData> {
        return recipeIngredientDao
            .getForRecipe(recipeId)
            .map { row ->
                RecipeIngredientData(
                    id = row.recipeIngredientId,
                    units = UnitsEnum.getById(row.selectedUnitId)!!,
                    amount = row.selectedAmount,
                    ingredient = ExistingIngredientData(
                        id = row.ingredientId,
                        name = row.ingredientName,
                        dimension = UnitDimensionsEnum.getById(row.dimensionId)!!,
                        amount = row.baseAmount,
                        calories = row.baseCalories,
                        fat = row.baseFat,
                        protein = row.baseProtein,
                        carbohydrates = row.baseCarbohydrates
                    )
                )
            }
    }

    @Transaction
    suspend fun saveRecipeIngredients(
        recipeId: Long,
        oldIngredients: List<RecipeIngredientData>,
        newIngredients: List<RecipeIngredientData>
    ) {
        val oldIngredientsMap = oldIngredients
            .filter { it.id != null }
            .associateBy { it.id!! }

        val newIngredientsMap = newIngredients
            .filter { it.id != null }
            .associateBy { it.id!! }

        val ingredientsToInsert = newIngredients
            .filter { it.id == null }
            .map { RecipeIngredient(
                amount = it.amount,
                unitId = it.units.id,
                recipeId = recipeId,
                ingredientId = it.ingredient.id
            ) }
        val ingredientsToUpdate = mutableListOf<RecipeIngredient>()
        val ingredientsToDelete = mutableListOf<RecipeIngredient>()

        for ((id, newIngredientData) in newIngredientsMap) {
            val oldIngredientData = oldIngredientsMap[id] ?: continue

            val oldIngredientModel = RecipeIngredient(
                id = id,
                amount = oldIngredientData.amount,
                unitId = oldIngredientData.units.id,
                recipeId = recipeId,
                ingredientId = oldIngredientData.ingredient.id
            )

            val newIngredientModel = RecipeIngredient(
                id = id,
                amount = newIngredientData.amount,
                unitId = newIngredientData.units.id,
                recipeId = recipeId,
                ingredientId = newIngredientData.ingredient.id
            )

            if (oldIngredientModel != newIngredientModel) {
                ingredientsToUpdate.add(newIngredientModel)
            }
        }

        for ((id, oldIngredientData) in oldIngredientsMap) {
            if (id !in newIngredientsMap) {
                ingredientsToDelete.add(
                    RecipeIngredient(
                        id = id,
                        amount = oldIngredientData.amount,
                        unitId = oldIngredientData.units.id,
                        recipeId = recipeId,
                        ingredientId = oldIngredientData.ingredient.id
                    )
                )
            }
        }

        recipeIngredientDao.bulkDelete(ingredientsToDelete)
        recipeIngredientDao.bulkInsert(ingredientsToInsert)
        recipeIngredientDao.bulkUpdate(ingredientsToUpdate)
    }
}