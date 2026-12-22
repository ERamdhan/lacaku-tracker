package com.lacaku.tracker.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class CoverStorage(private val context: Context) {

    private val coversDir: File
        get() = File(context.filesDir, "covers").apply {
            if (!exists()) mkdirs()
        }

    suspend fun copyFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "cover_${UUID.randomUUID()}.jpg"
            val destFile = File(coversDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Gagal membaca gambar dari galeri.")
            destFile.absolutePath
        }
    }

    fun deleteCover(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile == coversDir) {
                file.delete()
            }
        }
    }
}
