package com.ttstream.plus.data.local.database.dao

import androidx.room.*
import com.ttstream.plus.data.local.database.entity.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY watchedAt DESC LIMIT 100")
    fun getWatchHistory(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: WatchHistoryEntity)

    @Query("UPDATE watch_history SET position = :position, watchedAt = :watchedAt WHERE contentId = :contentId AND contentType = :contentType")
    suspend fun updatePosition(contentId: Long, contentType: String, position: Long, watchedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM watch_history WHERE id NOT IN (SELECT id FROM watch_history ORDER BY watchedAt DESC LIMIT 100)")
    suspend fun trimHistory()
}