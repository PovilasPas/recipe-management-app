package com.povilaspas.recipemanagementapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.povilaspas.recipemanagementapp.data.db.dao.ImageDao
import com.povilaspas.recipemanagementapp.data.db.dao.IngredientDao
import com.povilaspas.recipemanagementapp.data.db.dao.IngredientUnitConversionDao
import com.povilaspas.recipemanagementapp.data.db.dao.RecipeDao
import com.povilaspas.recipemanagementapp.data.db.dao.RecipeIngredientDao
import com.povilaspas.recipemanagementapp.data.db.entities.Image
import com.povilaspas.recipemanagementapp.data.db.entities.Ingredient
import com.povilaspas.recipemanagementapp.data.db.entities.IngredientUnitConversion
import com.povilaspas.recipemanagementapp.data.db.entities.Recipe
import com.povilaspas.recipemanagementapp.data.db.entities.RecipeIngredient

@Database(
    entities = [
        Ingredient::class,
        IngredientUnitConversion::class,
        Recipe::class,
        RecipeIngredient::class,
        Image::class
    ],
    version = 3
)
abstract class Database : RoomDatabase() {
    abstract fun ingredientDao(): IngredientDao
    abstract fun recipeDao(): RecipeDao
    abstract fun recipeIngredientDao(): RecipeIngredientDao
    abstract fun ingredientUnitConversionDao(): IngredientUnitConversionDao
    abstract fun imageDao(): ImageDao
}
