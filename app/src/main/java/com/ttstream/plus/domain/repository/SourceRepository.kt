package com.ttstream.plus.domain.repository

import com.ttstream.plus.domain.model.Source
import kotlinx.coroutines.flow.Flow

interface SourceRepository {
    fun getAllSources(): Flow<List<Source>>
    suspend fun addSource(source: Source): Long
    suspend fun updateSource(source: Source)
    suspend fun deleteSource(id: Long)
    suspend fun refreshSource(id: Long): Result<Unit>
}