package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.repository.ChannelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChannelRepositoryImpl @Inject constructor(
    private val channelDao: ChannelDao
) : ChannelRepository {

    override fun getAllChannels(): Flow<List<Channel>> {
        return channelDao.getAllChannels().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getChannelsBySource(sourceId: Long): Flow<List<Channel>> {
        return channelDao.getChannelsBySource(sourceId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getFavoriteChannels(): Flow<List<Channel>> {
        return channelDao.getFavoriteChannels().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchChannels(query: String): Flow<List<Channel>> {
        return channelDao.searchChannels(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(channelId: Long) {
        channelDao.toggleFavorite(channelId)
    }

    override suspend fun setChannelLocked(channelId: Long, locked: Boolean) {
        channelDao.setChannelLocked(channelId, locked)
    }

    private fun ChannelEntity.toDomain() = Channel(
        id = id,
        sourceId = sourceId,
        name = name,
        streamUrl = streamUrl,
        logoUrl = logoUrl,
        groupTitle = groupTitle,
        tvgId = tvgId,
        tvgName = tvgName,
        isFavorite = isFavorite,
        isLocked = isLocked,
        sortOrder = sortOrder
    )
}
