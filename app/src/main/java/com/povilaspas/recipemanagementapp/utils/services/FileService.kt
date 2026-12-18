package com.povilaspas.recipemanagementapp.utils.services

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.povilaspas.recipemanagementapp.utils.file.FileIntent
import com.povilaspas.recipemanagementapp.utils.file.FileMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class FileService(
    private val context: Context
) {
    suspend fun copyFile(uri: Uri, intent: FileIntent): FileMetadata? {
        return withContext(Dispatchers.IO) {
            val mimeType = context.contentResolver.getType(uri) ?: return@withContext null
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: return@withContext null

            val imageDirectory = File(context.filesDir, intent.destination)

            if (!imageDirectory.exists() && !imageDirectory.mkdirs()) {
                return@withContext null
            }

            val file = File(imageDirectory, "${UUID.randomUUID()}.${extension}")

            try {
                context
                    .contentResolver
                    .openInputStream(uri)
                    ?.use { inputStream ->
                        file.outputStream().use { outputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }

                FileMetadata(
                    path = file.absolutePath,
                    mimeType = mimeType
                )
            } catch (e: Exception) {
                file.delete()
                throw e
            }
        }
    }
}