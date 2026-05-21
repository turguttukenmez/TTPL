package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.domain.model.Episode
import com.ttstream.plus.domain.model.Season
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.repository.VodRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VodRepositoryImpl @Inject constructor(
    private val sourceDao: SourceDao,
    private val channelDao: ChannelDao
) : VodRepository {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private var cachedVod: List<VodItem> = emptyList()
    private var cachedSeries: List<Series> = emptyList()

    suspend fun loadAllContent() {
        val sources = sourceDao.getAllSources().map { it.filter { s -> s.type == "xtream" && s.isActive } }
        sources.collect { xtreamSources ->
            xtreamSources.forEach { source ->
                loadVodFromSource(source)
                loadSeriesFromSource(source)
            }
        }
    }

    private suspend fun loadVodFromSource(source: com.ttstream.plus.data.local.database.entity.SourceEntity) = coroutineScope {
        try {
            val baseUrl = if (source.url.endsWith("/")) source.url else "${source.url}/"
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val api = retrofit.create(XtreamApi::class.java)

            val categories = api.getVodCategories(source.username, source.password)
            val allVod = mutableListOf<VodItem>()

            categories.map { category ->
                async {
                    try {
                        api.getVodStreams(
                            username = source.username,
                            password = source.password,
                            categoryId = category.categoryId
                        ).map { vod ->
                            VodItem(
                                id = vod.streamId.toLong(),
                                sourceId = source.id,
                                name = vod.name,
                                streamUrl = "${baseUrl}movie/${source.username}/${source.password}/${vod.streamId}.ts",
                                posterUrl = vod.streamIcon ?: "",
                                genre = category.categoryName,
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

            cachedVod = allVod
        } catch (e: Exception) {
        }
    }

    private suspend fun loadSeriesFromSource(source: com.ttstream.plus.data.local.database.entity.SourceEntity) = coroutineScope {
        try {
            val baseUrl = if (source.url.endsWith("/")) source.url else "${source.url}/"
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val api = retrofit.create(XtreamApi::class.java)

            val categories = api.getVodCategories(source.username, source.password)
            val allSeries = mutableListOf<Series>()

            categories.map { category ->
                async {
                    try {
                        api.getSeries(
                            username = source.username,
                            password = source.password,
                            categoryId = category.categoryId
                        ).map { series ->
                            Series(
                                id = series.seriesId.toLong(),
                                sourceId = source.id,
                                name = series.name,
                                posterUrl = series.cover ?: "",
                                genre = category.categoryName,
                                year = "",
                                rating = series.rating ?: "",
                                description = series.plot ?: "",
                                seasons = emptyList()
                            )
                        }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().forEach { seriesList ->
                allSeries.addAll(seriesList)
            }

            cachedSeries = allSeries
        } catch (e: Exception) {
        }
    }

    override fun getAllVod(): Flow<List<VodItem>> = flowOf(cachedVod)

    override fun getVodByCategory(category: String): Flow<List<VodItem>> =
        flowOf(cachedVod.filter { it.genre == category })

    override fun getAllSeries(): Flow<List<Series>> = flowOf(cachedSeries)

    override fun searchVod(query: String): Flow<List<VodItem>> =
        flowOf(cachedVod.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.genre.contains(query, ignoreCase = true)
        })

    override suspend fun updateWatchPosition(vodId: Long, position: Long) {
    }
}
