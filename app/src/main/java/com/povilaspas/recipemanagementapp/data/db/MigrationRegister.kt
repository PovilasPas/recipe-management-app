package com.povilaspas.recipemanagementapp.data.db

import androidx.room.migration.Migration
import com.povilaspas.recipemanagementapp.data.db.migrations.MigrationAddCheckConstraintToImagesTable
import com.povilaspas.recipemanagementapp.data.db.migrations.MigrationAddConstraintsToIngredientUnitConversionsTable

object MigrationRegister {
    fun getMigrations(): Array<Migration>
    {
        return arrayOf(
            MigrationAddConstraintsToIngredientUnitConversionsTable,
            MigrationAddCheckConstraintToImagesTable
        )
    }
}
