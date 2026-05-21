package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.local.database.entity.SourceEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.data.remote.parser.M3UParser
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.repository.SourceRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SourceRepositoryImpl @Inject constructor(
    private val sourceDao: SourceDao,
    private val channelDao: ChannelDao,
    private val m3uParser: M3UParser
) : SourceRepository {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        })
        .build()

    override fun getAllSources(): Flow<List<Source>> =
        sourceDao.getAllSources().map { list -> list.map { it.toDomain() } }

    override suspend fun addSource(source: Source): Long {
        val id = sourceDao.insertSource(source.toEntity())
        refreshSource(id)
        return id
    }

    override suspend fun updateSource(source: Source) {
        sourceDao.updateSource(source.toEntity())
    }

    override suspend fun deleteSource(id: Long) {
        sourceDao.deleteSource(id)
        channelDao.deleteChannelsBySource(id)
    }

    override suspend fun refreshSource(id: Long): Result<Unit> {
        return try {
            val entity = sourceDao.getSourceById(id)
                ?: return Result.failure(Exception("Source not found"))

            when (entity.type) {
                "m3u" -> refreshM3u(entity)
                "xtream" -> refreshXtream(entity)
                "stalker" -> refreshStalker(entity)
                else -> Result.failure(Exception("Unknown source type: ${entity.type}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun refreshM3u(entity: SourceEntity): Result<Unit> {
        return try {
            val request = Request.Builder().url(entity.url).build()
            val response = okHttpClient.newCall(request).execute()
            val content = response.body?.string()
                ?: return Result.failure(Exception("Empty response"))

            val channels = m3uParser.parse(content, entity.id)
            channelDao.deleteChannelsBySource(entity.id)
            channelDao.insertChannels(channels.map { it.toEntity() })
            sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun refreshXtream(entity: SourceEntity): Result<Unit> = coroutineScope {
        try {
            val baseUrl = if (entity.url.endsWith("/")) entity.url else "${entity.url}/"

            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val api = retrofit.create(XtreamApi::class.java)

            val categories = api.getLiveCategories(
                username = entity.username,
                password = entity.password
            )

            val allChannels = mutableListOf<ChannelEntity>()

            categories.map { category ->
                async {
                    try {
                        api.getLiveStreams(
                            username = entity.username,
                            password = entity.password,
                            categoryId = category.categoryId
                        ).map { stream ->
                            ChannelEntity(
                                sourceId = entity.id,
                                name = stream.name,
                                streamUrl = "${baseUrl}live/${entity.username}/${entity.password}/${stream.streamId}.ts",
                                logoUrl = stream.streamIcon ?: "",
                                groupTitle = category.categoryName,
                                tvgId = stream.epgChannelId ?: "",
                                tvgName = stream.name,
                                sortOrder = 0
                            )
                        }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().forEach { channels ->
                allChannels.addAll(channels)
            }

            allChannels.forEachIndexed { index, channel ->
                allChannels[index] = channel.copy(sortOrder = index)
            }

            channelDao.deleteChannelsBySource(entity.id)
            channelDao.insertChannels(allChannels)
            sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun refreshStalker(entity: SourceEntity): Result<Unit> {
        return Result.success(Unit)
    }

    private fun SourceEntity.toDomain() = Source(
        id = id,
        name = name,
        type = type,
        url = url,
        username = username,
        password = password,
        epgUrl = epgUrl,
        isActive = isActive,
        lastUpdated = lastUpdated
    )

    private fun Source.toEntity() = SourceEntity(
        id = id,
        name = name,
        type = type,
        url = url,
        username = username,
        password = password,
        epgUrl = epgUrl,
        isActive = isActive,
        lastUpdated = lastUpdated
    )

    private fun Channel.toEntity() = ChannelEntity(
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
