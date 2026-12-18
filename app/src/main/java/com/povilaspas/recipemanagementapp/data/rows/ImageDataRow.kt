package com.povilaspas.recipemanagementapp.data.rows

import androidx.room.ColumnInfo

data class ImageDataRow(
    val id: Long,
    @ColumnInfo(name="mime_type")
    val mimeType: String,
    val path: String
)
