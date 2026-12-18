package com.povilaspas.recipemanagementapp.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredients",
    indices = [Index(value = ["dimension_id"])]
)
data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Double,
    val calories: Double,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double,
    @ColumnInfo(name = "dimension_id")
    val dimensionId: Long
)
