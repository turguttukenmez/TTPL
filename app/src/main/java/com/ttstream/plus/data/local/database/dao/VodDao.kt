package com.ttstream.plus.data.local.database.dao

import androidx.room.*
import com.ttstream.plus.data.local.database.entity.VodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VodDao {
    @Query("SELECT * FROM vod_items ORDER BY name ASC")
    fun getAllVod(): Flow<List<VodEntity>>

    @Query("SELECT * FROM vod_items WHERE sourceId = :sourceId")
    fun getVodBySource(sourceId: Long): Flow<List<VodEntity>>

    @Query("SELECT * FROM vod_items WHERE genre = :genre")
    fun getVodByGenre(genre: String): Flow<List<VodEntity>>

    @Query("SELECT * FROM vod_items WHERE name LIKE '%' || :q || '%' OR description LIKE '%' || :q || '%'")
    fun searchVod(q: String): Flow<List<VodEntity>>

    @Query("SELECT * FROM vod_items WHERE id = :id")
    suspend fun getVodById(id: Long): VodEntity?

    @Query("SELECT * FROM vod_items WHERE watchPosition > 0 ORDER BY watchPosition DESC")
    fun getContinueWatching(): Flow<List<VodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVod(items: List<VodEntity>)

    @Query("UPDATE vod_items SET watchPosition = :pos, isWatched = :watched WHERE id = :id")
    suspend fun updateProgress(id: Long, pos: Long, watched: Boolean)

    @Query("DELETE FROM vod_items WHERE sourceId = :sourceId")
    suspend fun deleteBySource(sourceId: Long)
}