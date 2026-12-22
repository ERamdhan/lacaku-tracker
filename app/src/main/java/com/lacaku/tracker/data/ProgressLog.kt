package com.lacaku.tracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "progress_logs",
    foreignKeys = [
        ForeignKey(
            entity = MediaItem::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mediaId"), Index("timestamp")]
)
data class ProgressLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaId: Long,
    val mediaTitle: String,
    val season: Int = 1,
    val oldProgress: Int = 0,
    val newProgress: Int = 0,
    val action: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
