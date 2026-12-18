package com.povilaspas.recipemanagementapp.data.repositories

import com.povilaspas.recipemanagementapp.data.db.dao.IngredientUnitConversionDao
import com.povilaspas.recipemanagementapp.data.db.entities.IngredientUnitConversion
import com.povilaspas.recipemanagementapp.data.enums.UnitDimensionsEnum
import com.povilaspas.recipemanagementapp.data.enums.UnitsEnum
import com.povilaspas.recipemanagementapp.data.models.IngredientUnitConversionData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class IngredientUnitConversionRepository(
    private val ingredientUnitConversionDao: IngredientUnitConversionDao,
) {
    fun observeForIngredient(ingredientId: Long): Flow<List<IngredientUnitConversionData>> {
        return ingredientUnitConversionDao
            .observeForIngredient(ingredientId)
            .map { items ->
                items.map { item ->
                    IngredientUnitConversionData(
                        id = item.id,
                        ingredientId = item.ingredientId,
                        targetDimension = UnitDimensionsEnum.getById(item.targetDimensionId)!!,
                        targetUnit = UnitsEnum.getById(item.targetUnitId)!!,
                        targetAmount = item.targetAmount,
                        sourceDimension = UnitDimensionsEnum.getById(item.sourceDimensionId)!!,
                        sourceUnit = UnitsEnum.getById(item.sourceUnitId)!!,
                        sourceAmount = item.sourceAmount,
                        directFactor = item.directFactor,
                        inverseFactor = item.inverseFactor,
                        isDirect = true
                    )
                }
            }
    }

    suspend fun getForRecipe(recipeId: Long): List<IngredientUnitConversionData> {
        return ingredientUnitConversionDao
            .getForRecipe(recipeId)
            .map { item ->
                IngredientUnitConversionData(
                    id = item.id,
                    ingredientId = item.ingredientId,
                    targetDimension = UnitDimensionsEnum.getById(item.targetDimensionId)!!,
                    targetUnit = UnitsEnum.getById(item.targetUnitId)!!,
                    targetAmount = item.targetAmount,
                    sourceDimension = UnitDimensionsEnum.getById(item.sourceDimensionId)!!,
                    sourceUnit = UnitsEnum.getById(item.sourceUnitId)!!,
                    sourceAmount = item.sourceAmount,
                    directFactor = item.directFactor,
                    inverseFactor = item.inverseFactor,
                    isDirect = true
                )
            }
    }

    suspend fun getById(ingredientId: Long, conversionId: Long): IngredientUnitConversionData? {
        return ingredientUnitConversionDao.getById(ingredientId, conversionId)?.let { conversion ->
            IngredientUnitConversionData(
                id = conversion.id,
                ingredientId = conversion.ingredientId,
                targetDimension = UnitDimensionsEnum.getById(conversion.targetDimensionId)!!,
                targetUnit = UnitsEnum.getById(conversion.targetUnitId)!!,
                targetAmount = conversion.targetAmount,
                sourceDimension = UnitDimensionsEnum.getById(conversion.sourceDimensionId)!!,
                sourceUnit = UnitsEnum.getById(conversion.sourceUnitId)!!,
                sourceAmount = conversion.sourceAmount,
                directFactor = conversion.directFactor,
                inverseFactor = conversion.inverseFactor,
                isDirect = true
            )
        }
    }

    suspend fun insert(ingredientId: Long, data: IngredientUnitConversionData) {
        val conversion = IngredientUnitConversion(
            ingredientId = ingredientId,
            targetDimensionId = data.targetDimension.id,
            targetUnitId = data.targetUnit.id,
            targetAmount = data.targetAmount,
            sourceDimensionId = data.sourceDimension.id,
            sourceUnitId = data.sourceUnit.id,
            sourceAmount = data.sourceAmount,
            directFactor = data.directFactor,
            inverseFactor = data.inverseFactor
        )

        ingredientUnitConversionDao.insert(conversion)
    }

    suspend fun update(ingredientId: Long, conversionId: Long, data: IngredientUnitConversionData) {
        val conversion = IngredientUnitConversion(
            id = conversionId,
            ingredientId = ingredientId,
            targetDimensionId = data.targetDimension.id,
            targetUnitId = data.targetUnit.id,
            targetAmount = data.targetAmount,
            sourceDimensionId = data.sourceDimension.id,
            sourceUnitId = data.sourceUnit.id,
            sourceAmount = data.sourceAmount,
            directFactor = data.directFactor,
            inverseFactor = data.inverseFactor
        )

        ingredientUnitConversionDao.update(conversion)
    }

    suspend fun delete(ingredientId: Long, conversionId: Long) {
        ingredientUnitConversionDao.delete(ingredientId, conversionId)
    }
}