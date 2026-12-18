package com.povilaspas.recipemanagementapp.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.povilaspas.recipemanagementapp.data.db.entities.IngredientUnitConversion
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientUnitConversionDao {
    @Query("SELECT * FROM ingredient_unit_conversions WHERE ingredient_id = :ingredientId")
    fun observeForIngredient(ingredientId: Long): Flow<List<IngredientUnitConversion>>

    @Query("""
        SELECT
            iuc.*
        FROM recipe_ingredients ri
            JOIN ingredients i ON ri.ingredient_id = i.id
            JOIN ingredient_unit_conversions iuc ON iuc.ingredient_id = i.id
        WHERE ri.recipe_id = :recipeId
    """)
    suspend fun getForRecipe(recipeId: Long): List<IngredientUnitConversion>

    @Query("""
        SELECT * 
        FROM Ingredient_unit_conversions 
        WHERE ingredient_id = :ingredientId AND id = :conversionId
    """)
    suspend fun getById(ingredientId: Long, conversionId: Long): IngredientUnitConversion?

    @Insert
    suspend fun insert(conversion: IngredientUnitConversion): Long

    @Update
    suspend fun update(conversion: IngredientUnitConversion)

    @Query("""
        DELETE 
        FROM ingredient_unit_conversions 
        WHERE ingredient_id = :ingredientId AND id = :conversionId
    """)
    suspend fun delete(ingredientId: Long, conversionId: Long)
}