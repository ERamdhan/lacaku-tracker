package com.lacaku.tracker.data

import kotlinx.coroutines.flow.Flow

class MediaRepository(
    private val dao: MediaDao,
    private val logDao: ProgressLogDao
) {

    val allItems: Flow<List<MediaItem>> = dao.observeAll()

    val recentLogs: Flow<List<ProgressLog>> = logDao.observeRecent()

    fun observeById(id: Long): Flow<MediaItem?> = dao.observeById(id)

    fun observeLogsForMedia(mediaId: Long): Flow<List<ProgressLog>> =
        logDao.observeByMediaId(mediaId)

    suspend fun getById(id: Long): MediaItem? = dao.getById(id)

    suspend fun getAll(): List<MediaItem> = dao.getAll()

    suspend fun getAllLogs(): List<ProgressLog> = logDao.getAll()

    suspend fun saveItem(item: MediaItem): Long {
        val now = System.currentTimeMillis()
        return if (item.id == 0L) {
            val completedAt = if (item.status == MediaStatus.COMPLETED.name) now else null
            val newId = dao.insert(
                item.copy(
                    completedAt = completedAt,
                    createdAt = now,
                    updatedAt = now
                )
            )
            logDao.insert(
                ProgressLog(
                    mediaId = newId,
                    mediaTitle = item.title,
                    season = item.season,
                    oldProgress = 0,
                    newProgress = item.currentProgress,
                    action = "Ditambahkan (${item.statusEnum().displayName})",
                    timestamp = now
                )
            )
            newId
        } else {
            val existing = dao.getById(item.id)
            val completedAt = when {
                item.status == MediaStatus.COMPLETED.name -> existing?.completedAt ?: now
                else -> null
            }
            dao.update(
                item.copy(
                    completedAt = completedAt,
                    updatedAt = now
                )
            )
            if (existing != null) {
                val action = when {
                    existing.status != item.status && item.status == MediaStatus.COMPLETED.name -> "Ditandai selesai"
                    existing.status != item.status -> "Status → ${item.statusEnum().displayName}"
                    existing.currentProgress != item.currentProgress || existing.season != item.season -> "Progres diubah"
                    else -> null
                }
                if (action != null) {
                    logDao.insert(
                        ProgressLog(
                            mediaId = item.id,
                            mediaTitle = item.title,
                            season = item.season,
                            oldProgress = existing.currentProgress,
                            newProgress = item.currentProgress,
                            action = action,
                            timestamp = now
                        )
                    )
                }
            }
            item.id
        }
    }

    suspend fun incrementProgress(item: MediaItem) {
        val now = System.currentTimeMillis()
        val next = item.currentProgress + 1
        val total = item.totalProgress
        val capped = if (total != null && total > 0) next.coerceAtMost(total) else next
        if (capped == item.currentProgress) return

        val reachedTotal = total != null && total > 0 && capped >= total
        val newStatus = when {
            reachedTotal -> MediaStatus.COMPLETED.name
            item.status == MediaStatus.PLANNED.name -> MediaStatus.ONGOING.name
            else -> item.status
        }
        val completedAt = if (newStatus == MediaStatus.COMPLETED.name) item.completedAt ?: now else item.completedAt
        dao.update(
            item.copy(
                currentProgress = capped,
                status = newStatus,
                completedAt = completedAt,
                updatedAt = now
            )
        )
        logDao.insert(
            ProgressLog(
                mediaId = item.id,
                mediaTitle = item.title,
                season = item.season,
                oldProgress = item.currentProgress,
                newProgress = capped,
                action = if (reachedTotal) "Lanjut & selesai" else "Lanjut +1 ${item.categoryEnum().unitShort}",
                timestamp = now
            )
        )
    }

    suspend fun decrementProgress(item: MediaItem) {
        val next = (item.currentProgress - 1).coerceAtLeast(0)
        if (next == item.currentProgress) return
        val now = System.currentTimeMillis()
        dao.update(
            item.copy(
                currentProgress = next,
                updatedAt = now
            )
        )
        logDao.insert(
            ProgressLog(
                mediaId = item.id,
                mediaTitle = item.title,
                season = item.season,
                oldProgress = item.currentProgress,
                newProgress = next,
                action = "Koreksi -1 ${item.categoryEnum().unitShort}",
                timestamp = now
            )
        )
    }

    suspend fun deleteItem(id: Long) {
        dao.deleteById(id)
    }

    suspend fun restoreItems(
        items: List<MediaItem>,
        logs: List<ProgressLog>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            logDao.deleteAll()
            dao.deleteAll()
        }
        val idMap = mutableMapOf<Long, Long>()
        items.forEach { oldItem ->
            val oldId = oldItem.id
            val insertedId = dao.insert(oldItem.copy(id = 0L))
            if (oldId != 0L) {
                idMap[oldId] = insertedId
            }
        }
        val mappedLogs = logs.mapNotNull { log ->
            val newMediaId = idMap[log.mediaId] ?: return@mapNotNull null
            log.copy(id = 0L, mediaId = newMediaId)
        }
        if (mappedLogs.isNotEmpty()) {
            logDao.insertAll(mappedLogs)
        }
    }
}
