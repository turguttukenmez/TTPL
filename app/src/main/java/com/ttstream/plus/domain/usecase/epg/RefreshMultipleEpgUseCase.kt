package com.ttstream.plus.domain.usecase.epg

import com.ttstream.plus.data.repository.EpgCacheManager
import com.ttstream.plus.domain.model.Source
import javax.inject.Inject

// Birden fazla EPG kaynağını yenileme Use Case'i
class RefreshMultipleEpgUseCase @Inject constructor(
    private val epgCacheManager: EpgCacheManager
) {
    operator fun invoke(sources: List<Source>) {
        val epgUrls = sources
            .filter { it.epgUrl.isNotEmpty() }
            .map { it.epgUrl }

        if (epgUrls.isNotEmpty()) {
            epgCacheManager.scheduleEpgRefresh(epgUrls)
        }
    }
}