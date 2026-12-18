package com.povilaspas.recipemanagementapp.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "images",
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredient_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["ingredient_id"], unique = true),
        Index(value = ["recipe_id"], unique = true)
    ]
)
data class Image(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "mime_type")
    val mimeType: String,
    val path: String,
    @ColumnInfo(name = "ingredient_id")
    val ingredientId: Long? = null,
    @ColumnInfo(name = "recipe_id")
    val recipeId: Long? = null
)
