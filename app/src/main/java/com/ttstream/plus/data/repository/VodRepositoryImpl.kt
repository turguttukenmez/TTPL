package com.ttstream.plus.data.repository

import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.repository.VodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

// VOD ve dizi repository — Xtream API entegrasyonu için yer tutucu
@Singleton
class VodRepositoryImpl @Inject constructor() : VodRepository {

    override fun getAllVod(): Flow<List<VodItem>> = flowOf(emptyList())

    override fun getVodByCategory(category: String): Flow<List<VodItem>> = flowOf(emptyList())

    override fun getAllSeries(): Flow<List<Series>> = flowOf(emptyList())

    override fun searchVod(query: String): Flow<List<VodItem>> = flowOf(emptyList())

    override suspend fun updateWatchPosition(vodId: Long, position: Long) {
        // Room güncelleme — ileride uygulanacak
    }
}