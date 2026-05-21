package com.ttstream.plus.domain.usecase.epg

import com.ttstream.plus.domain.model.EpgProgram
import com.ttstream.plus.domain.repository.EpgRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEpgUseCase @Inject constructor(
    private val repository: EpgRepository
) {
    operator fun invoke(tvgId: String): Flow<List<EpgProgram>> =
        repository.getProgramsForChannel(tvgId)
}