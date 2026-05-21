package com.ttstream.plus.domain.usecase.source

import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.repository.SourceRepository
import javax.inject.Inject

// Yeni IPTV kaynağı ekler
class AddSourceUseCase @Inject constructor(
    private val repository: SourceRepository
) {
    suspend operator fun invoke(source: Source): Long =
        repository.addSource(source)
}