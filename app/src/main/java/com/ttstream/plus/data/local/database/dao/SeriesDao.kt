package com.ttstream.plus.data.local.database.dao

import androidx.room.*
import com.ttstream.plus.data.local.database.entity.EpisodeEntity
import com.ttstream.plus.data.local.database.entity.SeriesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesDao {
    @Query("SELECT * FROM series ORDER BY name ASC")
    fun getAllSeries(): Flow<List<SeriesEntity>>

    @Query("SELECT * FROM series WHERE id = :id")
    suspend fun getSeriesById(id: Long): SeriesEntity?

    @Query("SELECT * FROM series WHERE name LIKE '%' || :q || '%'")
    fun searchSeries(q: String): Flow<List<SeriesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(items: List<SeriesEntity>)

    @Query("DELETE FROM series WHERE sourceId = :sourceId")
    suspend fun deleteBySource(sourceId: Long)

    // Bölümler
    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId ORDER BY season ASC, episode ASC")
    fun getEpisodes(seriesId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId AND season = :season ORDER BY episode ASC")
    fun getEpisodesBySeason(seriesId: Long, season: Int): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(items: List<EpisodeEntity>)

    @Query("UPDATE episodes SET watchPosition = :pos, isWatched = :watched WHERE id = :id")
    suspend fun updateEpisodeProgress(id: Long, pos: Long, watched: Boolean)

    @Query("DELETE FROM episodes WHERE seriesId IN (SELECT id FROM series WHERE sourceId = :sourceId)")
    suspend fun deleteEpisodesBySource(sourceId: Long)
}