package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ArtStorage(private val appContext: Context) {

    private fun artDir(): File = File(appContext.filesDir, "art").apply { mkdirs() }

    suspend fun saveBitmap(bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "loreforge_${System.currentTimeMillis()}.jpg"
            val outFile = File(artDir(), fileName)
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
            }
            fileName
        }
    }

    fun listSavedArtFiles(): List<String> {
        val dir = artDir()
        return dir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".jpg") || it.name.endsWith(".png")) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { it.name }
            ?: emptyList()
    }

    fun loadArtFile(fileName: String): Bitmap? {
        if (fileName.isBlank()) return null
        val file = File(artDir(), fileName)
        if (!file.exists()) return null
        return BitmapFactory.decodeFile(file.absolutePath)
    }

    fun deleteArtFile(fileName: String): Boolean {
        if (fileName.isBlank()) return false
        return File(artDir(), fileName).delete()
    }
}
