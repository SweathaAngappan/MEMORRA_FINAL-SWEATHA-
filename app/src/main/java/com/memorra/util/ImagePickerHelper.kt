package com.memorra.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.min

/**
 * Helper class for managing image selection and storage for memories.
 */
class ImageStorageHelper(private val context: Context) {

    private val photoCacheDir: File
        get() {
            // Use app's external files directory instead of cache - persists across app restarts
            val filesDir = File(context.getExternalFilesDir(null), "photos")
            if (!filesDir.exists()) {
                filesDir.mkdirs()
            }
            return filesDir
        }

    /**
     * Copy image from URI to app's cache directory and return the local file path.
     */
    suspend fun saveImageFromUri(uri: Uri): String? = try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        if (inputStream != null) {
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val compressedBitmap = compressImage(bitmap)
            val timestamp = System.currentTimeMillis()
            val fileName = "photo_$timestamp.jpg"
            val file = File(photoCacheDir, fileName)

            FileOutputStream(file).use { fos ->
                compressedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            inputStream.close()
            file.absolutePath
        } else {
            null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }

    /**
     * Compress image to prevent storage bloat (max 1200px width/height, 85% quality).
     */
    private fun compressImage(bitmap: Bitmap): Bitmap {
        val maxDimension = 1200
        val scale = min(1f, minOf(
            maxDimension.toFloat() / bitmap.width,
            maxDimension.toFloat() / bitmap.height
        ))

        return if (scale < 1f) {
            val newWidth = (bitmap.width * scale).toInt()
            val newHeight = (bitmap.height * scale).toInt()
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        } else {
            bitmap
        }
    }

    /**
     * Delete a photo file from cache directory.
     */
    fun deletePhoto(filePath: String): Boolean = try {
        File(filePath).delete()
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

    /**
     * Delete all photos associated with a memory.
     */
    fun deletePhotos(photoPaths: String) {
        if (photoPaths.isBlank()) return
        photoPaths.split(",").forEach { path ->
            if (path.isNotBlank()) {
                deletePhoto(path.trim())
            }
        }
    }

    /**
     * Get photo file path list from comma-separated string.
     */
    fun getPhotoList(photoPaths: String): List<String> {
        if (photoPaths.isBlank()) return emptyList()
        return photoPaths.split(",").filter { it.isNotBlank() }.map { it.trim() }
    }

    /**
     * Convert photo list to comma-separated string for storage.
     */
    fun toPhotoPathString(photos: List<String>): String {
        return photos.joinToString(",")
    }

    /**
     * Get URI from file path for Compose Image display.
     */
    fun getFileUri(filePath: String): Uri? = try {
        val file = File(filePath)
        if (file.exists()) {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        } else {
            null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }

    /**
     * Clean up orphaned photos on app startup.
     * Disabled - photos are now stored in persistent external files directory
     */
    fun cleanupOrphanedPhotos() = try {
        // Photos are now persistent and won't be automatically cleaned up
        // Only delete when explicitly requested via deletePhoto or deletePhotos
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

