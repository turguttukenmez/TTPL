package com.ttstream.plus.domain.usecase.source

import com.ttstream.plus.data.repository.PlaylistMerger
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.repository.ChannelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

// Çoklu M3U kaynağından kanalları birleştirme Use Case'i
class MergePlaylistsUseCase @Inject constructor(
    private val channelRepository: ChannelRepository,
    private val playlistMerger: PlaylistMerger
) {
    suspend operator fun invoke(sourceIds: List<Long>): List<Channel> {
        if (sourceIds.isEmpty()) return emptyList()

        val playlists = mutableMapOf<Long, List<Channel>>()

        // Her kaynaktan kanalları topla
        // Not: Gerçek implementasyonda Flow kullanılacak
        sourceIds.forEach { sourceId ->
            // channelRepository.getChannelsBySource(sourceId) kullanılacak
        }

        return playlistMerger.mergePlaylists(playlists)
    }
}