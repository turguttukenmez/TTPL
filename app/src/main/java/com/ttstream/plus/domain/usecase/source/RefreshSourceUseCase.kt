package com.ttstream.plus.domain.usecase.source

import com.ttstream.plus.domain.repository.SourceRepository
import javax.inject.Inject

// Belirli bir kaynağı uzak sunucudan günceller
class RefreshSourceUseCase @Inject constructor(
    private val repository: SourceRepository
) {
    suspend operator fun invoke(sourceId: Long): Result<Unit> =
        repository.refreshSource(sourceId)
}