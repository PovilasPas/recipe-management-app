package com.povilaspas.recipemanagementapp.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.povilaspas.recipemanagementapp.data.db.entities.RecipeIngredient
import com.povilaspas.recipemanagementapp.data.rows.RecipeIngredientDataRow

@Dao
interface RecipeIngredientDao {
    @Query("""
        SELECT 
            ri.id AS recipeIngredientId,
            ri.unit_id AS selectedUnitId,
            ri.amount AS selectedAmount,
            i.id AS ingredientId,
            i.name AS ingredientName,
            i.dimension_id AS dimensionId,
            i.amount AS baseAmount,
            i.calories AS baseCalories,
            i.fat AS baseFat,
            i.protein AS baseProtein,
            i.carbohydrates AS baseCarbohydrates
        FROM recipe_ingredients ri
            JOIN ingredients i ON ri.ingredient_id = i.id
        WHERE ri.recipe_id = :recipeId
    """)
    suspend fun getForRecipe(recipeId: Long): List<RecipeIngredientDataRow>
    @Insert
    suspend fun bulkInsert(recipeIngredients: List<RecipeIngredient>): List<Long>
    @Update
    suspend fun bulkUpdate(recipeIngredients: List<RecipeIngredient>)
    @Delete
    suspend fun bulkDelete(recipeIngredients: List<RecipeIngredient>)
}