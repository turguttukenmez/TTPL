package com.ttstream.plus.domain.repository

import com.ttstream.plus.domain.model.Episode
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import kotlinx.coroutines.flow.Flow

interface VodRepository {
    fun getAllVod(): Flow<List<VodItem>>
    fun getVodByCategory(category: String): Flow<List<VodItem>>
    fun getContinueWatching(): Flow<List<VodItem>>
    fun getAllSeries(): Flow<List<Series>>
    fun searchVod(query: String): Flow<List<VodItem>>
    fun searchSeries(query: String): Flow<List<Series>>
    suspend fun getVodById(id: Long): VodItem?
    suspend fun getSeriesById(id: Long): Series?
    suspend fun getEpisodesForSeries(seriesId: Long): List<Episode>
    suspend fun updateWatchPosition(vodId: Long, position: Long)
    suspend fun updateEpisodeProgress(episodeId: Long, position: Long)
}