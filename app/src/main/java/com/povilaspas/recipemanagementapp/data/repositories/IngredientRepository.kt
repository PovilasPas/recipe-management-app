package com.povilaspas.recipemanagementapp.data.repositories

import android.net.Uri
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.povilaspas.recipemanagementapp.data.db.dao.IngredientDao
import com.povilaspas.recipemanagementapp.data.db.entities.Ingredient
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.models.ExistingImageData
import com.povilaspas.recipemanagementapp.data.models.ExistingIngredientData
import com.povilaspas.recipemanagementapp.data.models.IngredientData
import com.povilaspas.recipemanagementapp.data.models.IngredientListData
import com.povilaspas.recipemanagementapp.data.models.IngredientSearchFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class IngredientRepository(private val ingredientDao: IngredientDao) {
    fun observePaged(query: String): Flow<PagingData<IngredientListData>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ingredientDao.getPaged(query) }
        ).flow
            .map { page ->
                page.map { row ->
                    IngredientListData(
                        ingredient = ExistingIngredientData(
                            id = row.ingredient.id,
                            name = row.ingredient.name,
                            dimension = UnitDimensionsEnum.getById(row.ingredient.dimensionId)!!,
                            amount = row.ingredient.amount,
                            calories = row.ingredient.calories,
                            fat = row.ingredient.fat,
                            protein = row.ingredient.protein,
                            carbohydrates = row.ingredient.carbohydrates,
                        ),
                        isUsedInRecipe = row.isUsedInRecipe,
                        image = row.image?.let {
                            ExistingImageData(
                                id = it.id,
                                uri = Uri.fromFile(File(it.path))
                            )
                        }
                    )
                }
            }
    }

    fun search(filter: IngredientSearchFilter): Flow<PagingData<ExistingIngredientData>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = true
            ),
            pagingSourceFactory = { ingredientDao.search(filter.query, filter.excludedIds) }
        ).flow
            .map { pagingData ->
                pagingData.map { ingredient ->
                    ExistingIngredientData(
                        id = ingredient.id,
                        name = ingredient.name,
                        dimension = UnitDimensionsEnum.getById(ingredient.dimensionId)!!,
                        amount = ingredient.amount,
                        calories = ingredient.calories,
                        protein = ingredient.protein,
                        carbohydrates = ingredient.carbohydrates,
                        fat = ingredient.fat
                    )
                }
            }
    }

    suspend fun getById(id: Long) : IngredientData? {
        return ingredientDao.getById(id)?.let { ingredient ->
            IngredientData(
                id = ingredient.id,
                name = ingredient.name,
                amount = ingredient.amount,
                calories = ingredient.calories,
                protein = ingredient.protein,
                carbohydrates = ingredient.carbohydrates,
                fat = ingredient.fat,
                dimension = UnitDimensionsEnum.getById(ingredient.dimensionId)!!
            )
        }
    }

    suspend fun insert(data: IngredientData): Long {
        val ingredient = Ingredient(
            name = data.name,
            amount = data.amount,
            calories = data.calories,
            protein = data.protein,
            carbohydrates = data.carbohydrates,
            fat = data.fat,
            dimensionId = data.dimension.id
        )

        return ingredientDao.insert(ingredient)
    }

    suspend fun update(id: Long, data: IngredientData) {
        val ingredient = Ingredient(
            id = id,
            name = data.name,
            amount = data.amount,
            calories = data.calories,
            protein = data.protein,
            carbohydrates = data.carbohydrates,
            fat = data.fat,
            dimensionId = data.dimension.id
        )

        ingredientDao.update(ingredient)
    }

    suspend fun bulkDelete(ids: Set<Long>) {
        ingredientDao.bulkDelete(ids)
    }
}