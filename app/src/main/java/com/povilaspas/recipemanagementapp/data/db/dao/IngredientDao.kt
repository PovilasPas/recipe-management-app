package com.povilaspas.recipemanagementapp.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.povilaspas.recipemanagementapp.data.db.entities.Ingredient
import com.povilaspas.recipemanagementapp.data.rows.IngredientListDataRow

@Dao
interface IngredientDao {
    @Query("""
        SELECT 
            i.*,
            EXISTS(
                SELECT 1
                FROM recipe_ingredients ri JOIN recipes r ON ri.recipe_id = r.id
                WHERE ri.ingredient_id = i.id
            ) AS is_used_in_recipe,
            img.id AS image_id,
            img.mime_type AS image_mime_type,
            img.path AS image_path
        FROM ingredients i LEFT JOIN images img ON i.id = img.ingredient_id
        WHERE i.name LIKE '%' || :query || '%' 
    """)
    fun getPaged(query: String): PagingSource<Int, IngredientListDataRow>

    @Query("""
        SELECT * FROM ingredients 
        WHERE name LIKE '%' || :query || '%' AND id NOT IN (:excludedIds)
        ORDER BY name ASC    
    """)
    fun search(query: String, excludedIds: Set<Long>): PagingSource<Int, Ingredient>

    @Query("SELECT * FROM ingredients i WHERE i.id = :id")
    suspend fun getById(id: Long): Ingredient?

    @Insert
    suspend fun insert(ingredient: Ingredient): Long

    @Update
    suspend fun update(ingredient: Ingredient)

    @Delete
    suspend fun delete(ingredient: Ingredient)

    @Query("DELETE FROM ingredients WHERE id IN (:ids)")
    suspend fun bulkDelete(ids: Set<Long>)
}