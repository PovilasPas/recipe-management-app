package com.povilaspas.recipemanagementapp.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MigrationAddConstraintsToIngredientUnitConversionsTable : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Replace Room's single-column declaration with the unordered dimension pair index.
        db.execSQL("DROP INDEX IF EXISTS unique_source_and_target_dimensions")
        db.execSQL("""
            CREATE UNIQUE INDEX unique_source_and_target_dimensions
            ON ingredient_unit_conversions (
                ingredient_id,
                MIN(source_dimension_id, target_dimension_id),
                MAX(source_dimension_id, target_dimension_id)
            )
        """.trimIndent())
    }
}
