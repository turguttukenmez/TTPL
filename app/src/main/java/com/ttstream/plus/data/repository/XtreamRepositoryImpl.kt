package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Source
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

// Xtream Codes API'si için repository implementasyonu
// StreamVault referans: tam Xtream entegrasyonu
@Singleton
class XtreamRepositoryImpl @Inject constructor(
    private val channelDao: ChannelDao,
    private val okHttpClient: OkHttpClient
) {
    // Dinamik Retrofit instance'ı oluşturur
    private fun createXtreamApi(baseUrl: String): XtreamApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl.ensureTrailingSlash())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(XtreamApi::class.java)
    }

    // Xtream kaynağından kanalları yükler
    suspend fun loadXtreamChannels(source: Source): Result<Int> {
        return try {
            val baseUrl = source.url.ensureTrailingSlash()
            val api = createXtreamApi(baseUrl)

            // Önce kategorileri al
            val categories = api.getLiveCategories(
                username = source.username,
                password = source.password
            )

            // Tüm kategorilerdeki kanalları al
            val allChannels = mutableListOf<Channel>()
            categories.forEach { category ->
                val streams = api.getLiveStreams(
                    username = source.username,
                    password = source.password,
                    categoryId = category.categoryId
                )

                streams.forEach { stream ->
                    val channel = Channel(
                        sourceId = source.id,
                        name = stream.name,
                        streamUrl = "${baseUrl}live/${source.username}/${source.password}/${stream.streamId}.ts",
                        logoUrl = stream.streamIcon,
                        groupTitle = category.categoryName,
                        tvgId = stream.epgChannelId,
                        sortOrder = allChannels.size
                    )
                    allChannels.add(channel)
                }
            }

            // Veritabanına kaydet
            channelDao.deleteChannelsBySource(source.id)
            channelDao.insertChannels(allChannels.map { it.toEntity() })

            Result.success(allChannels.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun Channel.toEntity() = ChannelEntity(
        sourceId = sourceId,
        name = name,
        streamUrl = streamUrl,
        logoUrl = logoUrl,
        groupTitle = groupTitle,
        tvgId = tvgId,
        tvgName = tvgName,
        sortOrder = sortOrder
    )

    private fun String.ensureTrailingSlash(): String =
        if (endsWith("/")) this else "$this/"
}