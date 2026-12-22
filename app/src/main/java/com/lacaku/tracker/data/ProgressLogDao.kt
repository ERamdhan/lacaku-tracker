package com.lacaku.tracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressLogDao {
    @Query("SELECT * FROM progress_logs WHERE mediaId = :mediaId ORDER BY timestamp DESC")
    fun observeByMediaId(mediaId: Long): Flow<List<ProgressLog>>

    @Query("SELECT * FROM progress_logs ORDER BY timestamp DESC LIMIT 200")
    fun observeRecent(): Flow<List<ProgressLog>>

    @Query("SELECT * FROM progress_logs ORDER BY timestamp DESC")
    suspend fun getAll(): List<ProgressLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ProgressLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<ProgressLog>)

    @Query("DELETE FROM progress_logs")
    suspend fun deleteAll()
}
