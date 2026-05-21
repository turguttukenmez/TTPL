package com.ttstream.plus.domain.usecase.vod

import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.repository.VodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSeriesUseCase @Inject constructor(
    private val repository: VodRepository
) {
    operator fun invoke(): Flow<List<Series>> =
        repository.getAllSeries()
}