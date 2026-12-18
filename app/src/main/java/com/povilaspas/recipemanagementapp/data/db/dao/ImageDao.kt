package com.povilaspas.recipemanagementapp.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.povilaspas.recipemanagementapp.data.db.entities.Image

@Dao
interface ImageDao {
    @Query("SELECT * FROM images WHERE ingredient_id = :ingredientId")
    suspend fun getForIngredient(ingredientId: Long): Image?

    @Query("SELECT * FROM images WHERE recipe_id = :recipeId")
    suspend fun getForRecipe(recipeId: Long): Image?

    @Insert
    suspend fun insert(image: Image): Long

    @Update
    suspend fun update(image: Image)

    @Query("DELETE FROM images WHERE id = :imageId")
    suspend fun deleteById(imageId: Long)
}