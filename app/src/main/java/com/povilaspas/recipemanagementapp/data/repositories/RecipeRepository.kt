package com.povilaspas.recipemanagementapp.data.repositories

import android.net.Uri
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.Transaction
import com.povilaspas.recipemanagementapp.data.db.dao.RecipeDao
import com.povilaspas.recipemanagementapp.data.db.dao.RecipeIngredientDao
import com.povilaspas.recipemanagementapp.data.db.entities.Recipe
import com.povilaspas.recipemanagementapp.data.db.entities.RecipeIngredient
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingImageData
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.data.models.ExistingRecipeData
import com.povilaspas.recipemanagementapp.data.models.RecipeData
import com.povilaspas.recipemanagementapp.data.models.RecipeIngredientData
import com.povilaspas.recipemanagementapp.data.models.RecipeListData
import com.povilaspas.recipemanagementapp.data.models.RecipeWithIngredientsData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator

class RecipeRepository(
    private val recipeDao: RecipeDao,
) {
    fun observePaged(query: String): Flow<PagingData<RecipeListData>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { recipeDao.getPaged(query) }
    ).flow
        .map { page ->
            page.map { row ->
                RecipeListData(
                    recipe = ExistingRecipeData(
                        id = row.recipe.id,
                        name = row.recipe.name
                    ),
                    image = row.image?.let {
                        ExistingImageData(
                            id = it.id,
                            uri = Uri.fromFile(File(it.path))
                        )
                    }
                )
            }
        }

    suspend fun getById(id: Long): RecipeData? {
        val recipe = recipeDao.getById(id) ?: return null

        return RecipeData(
            id = recipe.id,
            name = recipe.name
        )
    }

    suspend fun insert(data: RecipeData): Long {
        return recipeDao.insert(Recipe(name = data.name))
    }

    suspend fun update(id: Long, data: RecipeData) {
        recipeDao.update(Recipe(id = id, name = data.name))
    }

    suspend fun bulkDelete(ids: Set<Long>) {
        recipeDao.bulkDelete(ids)
    }
}