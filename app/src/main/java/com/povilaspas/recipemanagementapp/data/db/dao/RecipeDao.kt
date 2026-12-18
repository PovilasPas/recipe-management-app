package com.povilaspas.recipemanagementapp.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.povilaspas.recipemanagementapp.data.db.entities.Recipe
import com.povilaspas.recipemanagementapp.data.rows.RecipeListDataRow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes")
    fun getAll(): PagingSource<Int, Recipe>

    @Query("""
        SELECT
            r.*,
            img.id AS image_id,
            img.mime_type AS image_mime_type,
            img.path AS image_path
        FROM recipes r LEFT JOIN images img ON r.id = img.recipe_id
        WHERE r.name LIKE '%' || :query || '%'
    """)
    fun getPaged(query: String): PagingSource<Int, RecipeListDataRow>
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getById(id: Long): Recipe?
    @Insert
    suspend fun insert(recipe: Recipe): Long
    @Update
    suspend fun update(recipe: Recipe)

    @Query("DELETE FROM recipes WHERE id IN (:ids)")
    suspend fun bulkDelete(ids: Set<Long>)
}