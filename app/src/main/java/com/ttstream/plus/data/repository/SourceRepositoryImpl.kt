package com.ttstream.plus.data.repository

import com.ttstream.plus.core.utils.Constants
import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.local.database.entity.SourceEntity
import com.ttstream.plus.data.remote.StalkerClient
import com.ttstream.plus.data.remote.XtreamClient
import com.ttstream.plus.data.remote.parser.M3UParser
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.repository.SourceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SourceRepositoryImpl @Inject constructor(
    private val sourceDao     : SourceDao,
    private val channelDao    : ChannelDao,
    private val m3uParser     : M3UParser,
    private val xtreamClient  : XtreamClient,
    private val stalkerClient : StalkerClient,
    private val okHttpClient  : OkHttpClient
) : SourceRepository {

    override fun getAllSources(): Flow<List<Source>> =
        sourceDao.getAllSources().map { list -> list.map { it.toDomain() } }

    override suspend fun addSource(source: Source): Long = withContext(Dispatchers.IO) {
        val id = sourceDao.insertSource(source.toEntity())
        // Kaynağı hemen yükle
        refreshSource(id)
        id
    }

    override suspend fun updateSource(source: Source) = withContext(Dispatchers.IO) {
        sourceDao.updateSource(source.toEntity())
    }

    override suspend fun deleteSource(id: Long) = withContext(Dispatchers.IO) {
        sourceDao.deleteSource(id)
        channelDao.deleteChannelsBySource(id)
    }

    override suspend fun refreshSource(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val entity = sourceDao.getSourceById(id)
            ?: return@withContext Result.failure(Exception("Source not found"))
        when (entity.type) {
            Constants.SOURCE_M3U     -> refreshM3u(entity)
            Constants.SOURCE_XTREAM  -> refreshXtream(entity)
            Constants.SOURCE_STALKER -> refreshStalker(entity)
            else                     -> Result.failure(Exception("Unknown source type"))
        }
    }

    // M3U listesini indir ve parse et
    private suspend fun refreshM3u(entity: SourceEntity): Result<Unit> = runCatching {
        val request  = Request.Builder().url(entity.url).build()
        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) error("HTTP ${response.code}")
        val content  = response.body?.string() ?: error("Empty M3U response")
        val channels = m3uParser.parse(content, entity.id)
        saveChannels(entity.id, channels.map { ch ->
            ChannelEntity(
                sourceId   = ch.sourceId,
                name       = ch.name,
                streamUrl  = ch.streamUrl,
                logoUrl    = ch.logoUrl,
                groupTitle = ch.groupTitle,
                tvgId      = ch.tvgId,
                tvgName    = ch.tvgName,
                sortOrder  = ch.sortOrder
            )
        })
        sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))
    }

    // Xtream Codes API'den kanal çek
    private suspend fun refreshXtream(entity: SourceEntity): Result<Unit> = runCatching {
        // Önce kimlik doğrula
        xtreamClient.authenticate(entity.url, entity.username, entity.password)
            .getOrThrow()

        // Kategorileri al
        val categories = xtreamClient.getLiveCategories(entity.url, entity.username, entity.password)
            .getOrElse { emptyList() }

        // Tüm kanalları al
        val streams = xtreamClient.getLiveStreams(entity.url, entity.username, entity.password)
            .getOrThrow()

        // Kategori id → name map
        val catMap = categories.associate { it.categoryId to it.categoryName }

        val channelEntities = streams.mapIndexed { index, stream ->
            val streamUrl = xtreamClient.buildStreamUrl(
                serverUrl  = entity.url,
                username   = entity.username,
                password   = entity.password,
                streamId   = stream.streamId
            )
            ChannelEntity(
                sourceId   = entity.id,
                name       = stream.name,
                streamUrl  = streamUrl,
                logoUrl    = stream.streamIcon,
                groupTitle = catMap[stream.categoryId] ?: "",
                tvgId      = stream.epgChannelId,
                tvgName    = stream.name,
                sortOrder  = index
            )
        }

        saveChannels(entity.id, channelEntities)
        sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))
    }

    // Stalker Portal'dan kanal çek
    private suspend fun refreshStalker(entity: SourceEntity): Result<Unit> = runCatching {
        // MAC adresi username alanında saklanır
        stalkerClient.authenticate(entity.url, entity.username).getOrThrow()

        val channels = stalkerClient.getChannels(entity.url, entity.username).getOrThrow()

        val channelEntities = channels.mapIndexed { index, ch ->
            ChannelEntity(
                sourceId   = entity.id,
                name       = ch.name,
                streamUrl  = ch.cmdUrl, // Ham cmd — oynatıcı resolve eder
                logoUrl    = ch.logoUrl,
                groupTitle = ch.category,
                tvgId      = ch.id,
                tvgName    = ch.name,
                sortOrder  = index
            )
        }

        saveChannels(entity.id, channelEntities)
        sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))
    }

    // Eski kanalları sil, yenileri kaydet
    private suspend fun saveChannels(sourceId: Long, channels: List<ChannelEntity>) {
        channelDao.deleteChannelsBySource(sourceId)
        if (channels.isNotEmpty()) {
            channelDao.insertChannels(channels)
        }
    }

    private fun SourceEntity.toDomain() = Source(
        id = id, name = name, type = type, url = url,
        username = username, password = password,
        epgUrl = epgUrl, isActive = isActive, lastUpdated = lastUpdated
    )

    private fun Source.toEntity() = SourceEntity(
        id = id, name = name, type = type, url = url,
        username = username, password = password,
        epgUrl = epgUrl, isActive = isActive, lastUpdated = lastUpdated
    )
}