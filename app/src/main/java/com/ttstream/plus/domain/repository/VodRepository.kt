package com.ttstream.plus.domain.repository

import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import kotlinx.coroutines.flow.Flow

interface VodRepository {
    fun getAllVod(): Flow<List<VodItem>>
    fun getVodByCategory(category: String): Flow<List<VodItem>>
    fun getAllSeries(): Flow<List<Series>>
    fun searchVod(query: String): Flow<List<VodItem>>
    suspend fun updateWatchPosition(vodId: Long, position: Long)
}