package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Source
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XtreamRepositoryImpl @Inject constructor(
    private val channelDao: ChannelDao
) {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        })
        .build()

    suspend fun loadChannels(source: Source): Result<Int> {
        return try {
            val baseUrl = source.url.trimEnd('/') + "/"
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val api = retrofit.create(XtreamApi::class.java)

            val categories = api.getLiveCategories(
                username = source.username,
                password = source.password
            )
            val allChannels = mutableListOf<Channel>()

            categories.forEach { category ->
                val streams = api.getLiveStreams(
                    username = source.username,
                    password = source.password,
                    categoryId = category.categoryId
                )
                streams.forEach { stream ->
                    allChannels.add(
                        Channel(
                            sourceId = source.id,
                            name = stream.name,
                            streamUrl = "${baseUrl}live/${source.username}/${source.password}/${stream.streamId}.ts",
                            logoUrl = stream.streamIcon ?: "",
                            groupTitle = category.categoryName,
                            tvgId = stream.epgChannelId ?: "",
                            tvgName = stream.name,
                            sortOrder = allChannels.size
                        )
                    )
                }
            }

            channelDao.deleteChannelsBySource(source.id)
            channelDao.insertChannels(allChannels.map { channel ->
                ChannelEntity(
                    sourceId = channel.sourceId,
                    name = channel.name,
                    streamUrl = channel.streamUrl,
                    logoUrl = channel.logoUrl,
                    groupTitle = channel.groupTitle,
                    tvgId = channel.tvgId,
                    tvgName = channel.tvgName,
                    sortOrder = channel.sortOrder
                )
            })

            Result.success(allChannels.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
