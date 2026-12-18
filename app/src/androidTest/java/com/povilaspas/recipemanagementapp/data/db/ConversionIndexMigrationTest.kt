package com.povilaspas.recipemanagementapp.data.db

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ConversionIndexMigrationTest {
    @Test
    fun starterAllowsDistinctPairsButRejectsBothDuplicateDirections() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "conversion-test-${UUID.randomUUID()}.db"
        val database = Room.databaseBuilder(context, Database::class.java, name)
            .createFromAsset("database/initial.db")
            .addMigrations(*MigrationRegister.getMigrations())
            .build()
        try {
            val db = database.openHelper.writableDatabase
            db.execSQL("""
                INSERT INTO ingredients (id, name, amount, calories, protein, carbohydrates, fat, dimension_id)
                VALUES (1, 'Flour', 1, 0, 0, 0, 0, 1)
            """.trimIndent())
            fun insert(source: Int, target: Int) {
                db.execSQL("""
                    INSERT INTO ingredient_unit_conversions (
                        ingredient_id, source_dimension_id, target_dimension_id,
                        source_unit_id, target_unit_id, source_amount, target_amount,
                        direct_factor, inverse_factor
                    ) VALUES (1, ?, ?, 1, 2, 1, 1, 1, 1)
                """.trimIndent(), arrayOf(source, target))
            }

            insert(1, 2)
            insert(1, 3)
            for ((source, target) in listOf(1 to 2, 2 to 1)) {
                try {
                    insert(source, target)
                    fail("Accepted duplicate conversion $source -> $target")
                } catch (_: SQLiteConstraintException) {
                    // Both directions represent the same pair.
                }
            }
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }
}
