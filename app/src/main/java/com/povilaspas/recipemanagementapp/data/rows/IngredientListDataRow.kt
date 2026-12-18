package com.povilaspas.recipemanagementapp.data.rows

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.povilaspas.recipemanagementapp.data.db.entities.Ingredient

data class IngredientListDataRow(
    @Embedded
    val ingredient: Ingredient,
    @ColumnInfo("is_used_in_recipe")
    val isUsedInRecipe: Boolean,
    @Embedded(prefix = "image_")
    val image: ImageDataRow?,
)
