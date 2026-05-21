package com.ttstream.plus.domain.repository

import com.ttstream.plus.domain.model.EpgProgram
import kotlinx.coroutines.flow.Flow

interface EpgRepository {
    fun getProgramsForChannel(tvgId: String): Flow<List<EpgProgram>>
    fun getCurrentProgram(tvgId: String): Flow<EpgProgram?>
    suspend fun fetchEpg(epgUrl: String): Result<Unit>
}