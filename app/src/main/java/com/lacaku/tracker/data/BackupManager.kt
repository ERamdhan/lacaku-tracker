package com.lacaku.tracker.data

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BackupPayload(
    val version: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val items: List<MediaItem> = emptyList(),
    val logs: List<ProgressLog> = emptyList()
)

class BackupManager(private val context: Context) {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportToUri(
        uri: Uri,
        items: List<MediaItem>,
        logs: List<ProgressLog>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupPayload(
                version = 2,
                exportedAt = System.currentTimeMillis(),
                items = items,
                logs = logs
            )
            val json = gson.toJson(payload)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Tidak dapat membuka lokasi file untuk menyimpan backup.")
            items.size
        }
    }

    suspend fun importFromUri(uri: Uri): Result<BackupPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Tidak dapat membaca file backup.")
                val payload = gson.fromJson(json, BackupPayload::class.java)
                payload?.copy(
                    items = payload.items.orEmpty(),
                    logs = payload.logs.orEmpty()
                ) ?: error("Format file backup tidak valid.")
            }
        }
}
