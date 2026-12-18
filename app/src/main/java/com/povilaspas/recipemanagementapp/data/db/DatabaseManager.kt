package com.povilaspas.recipemanagementapp.data.db

import android.content.Context
import android.util.Log
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class DatabaseManager(context: Context) {
    private val database: Database by lazy {
        Room.databaseBuilder(
            context,
            Database::class.java,
            "recipe_management_db"
        )
        .createFromAsset("database/initial.db")
        .addMigrations(*MigrationRegister.getMigrations())
        .build()
    }
    val ingredientDao get() = this.database.ingredientDao()
    val recipeDao get() = this.database.recipeDao()
    val recipeIngredientDao get() = this.database.recipeIngredientDao()
    val ingredientUnitConversionDao get() = this.database.ingredientUnitConversionDao()
    val imageDao get() = this.database.imageDao()

    fun initialize(): Flow<Result<Unit>> = flow {
        emit(
            runCatching {
                database.openHelper.writableDatabase
                Unit
            }
        )
    }.flowOn(Dispatchers.IO)
}
