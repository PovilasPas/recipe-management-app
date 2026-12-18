package com.povilaspas.recipemanagementapp.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredient_unit_conversions",
    indices = [
        Index(value = ["target_dimension_id"]),
        Index(value = ["source_dimension_id"]),
        // Migration 1 -> 2 enforces one conversion per unordered dimension pair with:
        // UNIQUE (
        //     ingredient_id,
        //     MIN(source_dimension_id, target_dimension_id),
        //     MAX(source_dimension_id, target_dimension_id)
        // )
        // Room 2.8 skips expressions during schema validation, so listing either
        // dimension here would cause a mismatch. Without the migration, this
        // declaration alone would allow only one conversion per ingredient.
        Index(
            name = "unique_source_and_target_dimensions",
            value = ["ingredient_id"],
            unique = true
        ),
    ],
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredient_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class IngredientUnitConversion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "ingredient_id")
    val ingredientId: Long,
    @ColumnInfo(name = "target_dimension_id")
    val targetDimensionId: Long,
    @ColumnInfo(name = "target_unit_id")
    val targetUnitId: Long,
    @ColumnInfo(name = "target_amount")
    val targetAmount: Double,
    @ColumnInfo(name = "source_dimension_id")
    val sourceDimensionId: Long,
    @ColumnInfo(name = "source_unit_id")
    val sourceUnitId: Long,
    @ColumnInfo(name = "source_amount")
    val sourceAmount: Double,
    @ColumnInfo(name = "direct_factor")
    val directFactor: Double,
    @ColumnInfo(name = "inverse_factor")
    val inverseFactor: Double
)
