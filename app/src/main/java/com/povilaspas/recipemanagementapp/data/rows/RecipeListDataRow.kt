package com.povilaspas.recipemanagementapp.data.rows

import androidx.room.Embedded
import com.povilaspas.recipemanagementapp.data.db.entities.Recipe

data class RecipeListDataRow(
    @Embedded
    val recipe: Recipe,
    @Embedded(prefix = "image_")
    val image: ImageDataRow?
)