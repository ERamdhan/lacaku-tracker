package com.lacaku.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val alternativeTitle: String = "",
    val category: String = MediaCategory.SERIES.name,
    val status: String = MediaStatus.ONGOING.name,
    val season: Int = 1,
    val currentProgress: Int = 0,
    val totalProgress: Int? = null,
    val rating: Int = 0,
    val notes: String = "",
    val tags: String = "",
    val coverPath: String = "",
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun MediaItem.categoryEnum(): MediaCategory = MediaCategory.fromName(category)

fun MediaItem.statusEnum(): MediaStatus = MediaStatus.fromName(status)

fun MediaItem.tagList(): List<String> =
    tags.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()

fun MediaItem.formatProgress(): String {
    val cat = categoryEnum()
    if (cat == MediaCategory.MOVIE && statusEnum() == MediaStatus.COMPLETED && currentProgress == 0) {
        return "Sudah ditonton"
    }
    if (cat == MediaCategory.MOVIE && currentProgress == 0 && totalProgress == null) {
        return "Belum dimulai"
    }
    val seasonPrefix = if (cat.usesSeason && season > 0) "S$season • " else ""
    val totalSuffix = totalProgress?.let { " / $it" } ?: ""
    return "$seasonPrefix${cat.unitShort} $currentProgress$totalSuffix"
}

fun MediaItem.progressFraction(): Float? {
    val total = totalProgress ?: return null
    if (total <= 0) return null
    return (currentProgress.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}
