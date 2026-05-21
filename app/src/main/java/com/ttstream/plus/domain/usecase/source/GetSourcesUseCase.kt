package com.ttstream.plus.domain.usecase.source

import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.repository.SourceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// Tüm kaynakları reaktif olarak getirir
class GetSourcesUseCase @Inject constructor(
    private val repository: SourceRepository
) {
    operator fun invoke(): Flow<List<Source>> =
        repository.getAllSources()
}