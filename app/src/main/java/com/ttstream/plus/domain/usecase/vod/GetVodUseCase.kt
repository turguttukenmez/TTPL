package com.ttstream.plus.domain.usecase.vod

import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.repository.VodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVodUseCase @Inject constructor(
    private val repository: VodRepository
) {
    operator fun invoke(): Flow<List<VodItem>> =
        repository.getAllVod()
}