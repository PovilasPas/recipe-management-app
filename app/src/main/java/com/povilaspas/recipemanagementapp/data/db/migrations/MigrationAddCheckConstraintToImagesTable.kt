package com.povilaspas.recipemanagementapp.data.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MigrationAddCheckConstraintToImagesTable : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE images_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                mime_type TEXT NOT NULL,
                path TEXT NOT NULL,
                ingredient_id INTEGER REFERENCES ingredients(id) ON DELETE CASCADE,
                recipe_id INTEGER REFERENCES recipes(id) ON DELETE CASCADE,
                CONSTRAINT exactly_one_owner CHECK ((ingredient_id IS NULL) <> (recipe_id IS NULL))
            )
        """.trimIndent())
        db.execSQL("""
            INSERT INTO images_new (id, mime_type, path, ingredient_id, recipe_id)
            SELECT id, mime_type, path, ingredient_id, recipe_id FROM images
        """.trimIndent())
        db.execSQL("DROP TABLE images")
        db.execSQL("ALTER TABLE images_new RENAME TO images")
        db.execSQL("CREATE UNIQUE INDEX index_images_ingredient_id ON images (ingredient_id)")
        db.execSQL("CREATE UNIQUE INDEX index_images_recipe_id ON images (recipe_id)")
    }
}
