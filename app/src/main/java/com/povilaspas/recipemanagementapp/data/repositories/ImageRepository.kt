package com.povilaspas.recipemanagementapp.data.repositories

import android.net.Uri
import androidx.core.net.toFile
import androidx.room.Transaction
import com.povilaspas.recipemanagementapp.data.db.dao.ImageDao
import com.povilaspas.recipemanagementapp.data.db.entities.Image
import com.povilaspas.recipemanagementapp.data.models.ImageData
import com.povilaspas.recipemanagementapp.utils.file.FileIntent
import com.povilaspas.recipemanagementapp.utils.file.FileMetadata
import com.povilaspas.recipemanagementapp.utils.services.FileService
import java.io.File

class ImageRepository(
    private val imageDao: ImageDao,
    private val fileService: FileService
) {
    suspend fun getForIngredient(ingredientId: Long): ImageData? {
        return imageDao.getForIngredient(ingredientId)?.let { toImageData(it) }
    }

    suspend fun getForRecipe(recipeId: Long): ImageData? {
        return imageDao.getForRecipe(recipeId)?.let { toImageData(it) }
    }

    @Transaction
    suspend fun saveForIngredient(
        ingredientId: Long,
        oldImageData: ImageData?,
        newImageData: ImageData?
    ) = save(oldImageData, newImageData, FileIntent.INGREDIENT_IMAGE) { metadata ->
        Image(path = metadata.path, mimeType = metadata.mimeType, ingredientId = ingredientId)
    }

    @Transaction
    suspend fun saveForRecipe(
        recipeId: Long,
        oldImageData: ImageData?,
        newImageData: ImageData?
    ) = save(oldImageData, newImageData, FileIntent.RECIPE_IMAGE) { metadata ->
        Image(path = metadata.path, mimeType = metadata.mimeType, recipeId = recipeId)
    }

    private suspend fun save(
        oldImage: ImageData?,
        newImage: ImageData?,
        intent: FileIntent,
        createImage: (FileMetadata) -> Image
    ) {
        if (oldImage != null && newImage == null) {
            imageDao.deleteById(oldImage.id!!)
            oldImage.uri.toFile().delete()

            return
        }

        if (oldImage == null && newImage != null) {
            val metadata = fileService.copyFile(newImage.uri, intent) ?: return
            imageDao.insert(createImage(metadata))

            return
        }

        if (oldImage != null && newImage != null && oldImage.uri != newImage.uri) {
            val metadata = fileService.copyFile(newImage.uri, intent) ?:return
            val image = createImage(metadata).copy(id = oldImage.id!!)

            imageDao.update(image)
            oldImage.uri.toFile().delete()
        }
    }

    private fun toImageData(image: Image): ImageData {
        return ImageData(
            id = image.id,
            uri = Uri.fromFile(File(image.path))
        )
    }
}
