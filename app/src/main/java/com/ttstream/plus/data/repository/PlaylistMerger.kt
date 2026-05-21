package com.ttstream.plus.data.repository

import com.ttstream.plus.domain.model.Channel
import javax.inject.Inject
import javax.inject.Singleton

// Birden fazla M3U listesini tek bir kanal listesinde birleştirir
// StreamVault referans: çoklu kaynak yönetimi
@Singleton
class PlaylistMerger @Inject constructor() {

    /**
     * Birden fazla M3U kaynağından gelen kanalları birleştirir.
     * Aynı isimli kanallar tek bir giriş altında toplanır,
     * farklı kaynaklardan gelen stream URL'leri yedek olarak saklanır.
     */
    fun mergePlaylists(playlists: Map<Long, List<Channel>>): List<Channel> {
        val mergedChannels = mutableMapOf<String, MergedChannelInfo>()

        playlists.forEach { (sourceId, channels) ->
            channels.forEach { channel ->
                val key = channel.name.lowercase().trim()
                val existing = mergedChannels[key]

                if (existing == null) {
                    mergedChannels[key] = MergedChannelInfo(
                        primaryChannel = channel.copy(sourceId = sourceId),
                        alternativeUrls = listOf(channel.streamUrl),
                        alternativeSources = listOf(sourceId)
                    )
                } else {
                    mergedChannels[key] = existing.copy(
                        alternativeUrls = existing.alternativeUrls + channel.streamUrl,
                        alternativeSources = existing.alternativeSources + sourceId
                    )
                }
            }
        }

        return mergedChannels.values.map { info ->
            info.primaryChannel.copy(
                // İlk URL birincil, diğerleri yedek
                streamUrl = info.alternativeUrls.first()
            )
        }
    }

    /**
     * İki kanal listesini karşılaştırır ve birleştirir.
     * Oxi-Test referans: basit ve hızlı birleştirme
     */
    fun quickMerge(existingChannels: List<Channel>, newChannels: List<Channel>): List<Channel> {
        val existingMap = existingChannels.associateBy { it.name.lowercase().trim() }
        val mergedList = existingChannels.toMutableList()

        newChannels.forEach { newChannel ->
            val key = newChannel.name.lowercase().trim()
            if (!existingMap.containsKey(key)) {
                mergedList.add(newChannel)
            }
        }

        return mergedList.sortedBy { it.groupTitle }
    }

    private data class MergedChannelInfo(
        val primaryChannel: Channel,
        val alternativeUrls: List<String>,
        val alternativeSources: List<Long>
    )
}