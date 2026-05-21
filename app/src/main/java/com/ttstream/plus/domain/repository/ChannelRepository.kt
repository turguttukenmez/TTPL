package com.ttstream.plus.domain.repository

import com.ttstream.plus.domain.model.Channel
import kotlinx.coroutines.flow.Flow

interface ChannelRepository {
    fun getAllChannels(): Flow<List<Channel>>
    fun getChannelsBySource(sourceId: Long): Flow<List<Channel>>
    fun getFavoriteChannels(): Flow<List<Channel>>
    fun searchChannels(query: String): Flow<List<Channel>>
    suspend fun toggleFavorite(channelId: Long)
    suspend fun setChannelLocked(channelId: Long, locked: Boolean)
}