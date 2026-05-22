package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.local.database.entity.SourceEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XtreamDataLoader @Inject constructor(
    private val sourceDao: SourceDao,
    private val channelDao: ChannelDao
) {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    var vodItems: List<VodItem> = emptyList()
    var seriesItems: List<Series> = emptyList()

    suspend fun loadAllData(serverUrl: String, username: String, password: String): Result<Int> =
        withContext(Dispatchers.IO) {
            try {
                val baseUrl = serverUrl.trimEnd('/') + "/"
                val retrofit = Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                val api = retrofit.create(XtreamApi::class.java)

                val sourceEntity = SourceEntity(
                    name = "Xtream",
                    type = "xtream",
                    url = serverUrl,
                    username = username,
                    password = password,
                    isActive = true,
                    lastUpdated = System.currentTimeMillis()
                )
                val sourceId = sourceDao.insertSource(sourceEntity)

                loadLiveChannels(api, baseUrl, username, password, sourceId)
                loadVod(api, baseUrl, username, password, sourceId)
                loadSeries(api, baseUrl, username, password, sourceId)

                Result.success(1)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }

    private suspend fun loadLiveChannels(
        api: XtreamApi, baseUrl: String, username: String, password: String, sourceId: Long
    ) = coroutineScope {
        try {
            val categories = api.getLiveCategories(username, password)
            val allChannels = mutableListOf<ChannelEntity>()

            categories.map { cat ->
                async {
                    try {
                        api.getLiveStreams(
                            username = username,
                            password = password,
                            categoryId = cat.categoryId
                        ).map { stream ->
                            ChannelEntity(
                                sourceId = sourceId,
                                name = stream.name,
                                streamUrl = "${baseUrl}live/$username/$password/${stream.streamId}.ts",
                                logoUrl = stream.streamIcon ?: "",
                                groupTitle = cat.categoryName,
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

            channelDao.deleteChannelsBySource(sourceId)
            channelDao.insertChannels(allChannels)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadVod(
        api: XtreamApi, baseUrl: String, username: String, password: String, sourceId: Long
    ) = coroutineScope {
        try {
            val categories = api.getVodCategories(username, password)
            val allVod = mutableListOf<VodItem>()

            categories.map { cat ->
                async {
                    try {
                        api.getVodStreams(
                            username = username,
                            password = password,
                            categoryId = cat.categoryId
                        ).map { vod ->
                            VodItem(
                                id = vod.streamId.toLong(),
                                sourceId = sourceId,
                                name = vod.name,
                                streamUrl = "${baseUrl}movie/$username/$password/${vod.streamId}.mp4",
                                posterUrl = vod.streamIcon ?: "",
                                genre = cat.categoryName,
                                year = "",
                                rating = vod.rating ?: "",
                                description = vod.plot ?: ""
                            )
                        }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().forEach { vodList ->
                allVod.addAll(vodList)
            }

            vodItems = allVod
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadSeries(
        api: XtreamApi, baseUrl: String, username: String, password: String, sourceId: Long
    ) = coroutineScope {
        try {
            val categories = api.getSeriesCategories(username, password)
            val allSeries = mutableListOf<Series>()

            categories.map { cat ->
                async {
                    try {
                        api.getSeries(
                            username = username,
                            password = password,
                            categoryId = cat.categoryId
                        ).map { s ->
                            Series(
                                id = s.seriesId.toLong(),
                                sourceId = sourceId,
                                name = s.name,
                                posterUrl = s.cover ?: "",
                                genre = cat.categoryName,
                                year = "",
                                rating = s.rating ?: "",
                                description = s.plot ?: ""
                            )
                        }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().forEach { seriesList ->
                allSeries.addAll(seriesList)
            }

            seriesItems = allSeries
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
