package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.local.database.entity.SourceEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import kotlinx.coroutines.Dispatchers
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
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    suspend fun loadAllData(
        serverUrl: String,
        username: String,
        password: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
            
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val api = retrofit.create(XtreamApi::class.java)

            val sourceEntity = SourceEntity(
                name = "Xtream Source",
                type = "xtream",
                url = serverUrl,
                username = username,
                password = password,
                isActive = true,
                lastUpdated = System.currentTimeMillis()
            )
            val sourceId = sourceDao.insertSource(sourceEntity)

            val categories = api.getLiveCategories(username, password)
            
            val allChannels = mutableListOf<ChannelEntity>()
            
            categories.forEach { category ->
                val streams = api.getLiveStreams(
                    username = username,
                    password = password,
                    categoryId = category.categoryId
                )
                
                streams.forEach { stream ->
                    allChannels.add(
                        ChannelEntity(
                            sourceId = sourceId,
                            name = stream.name,
                            streamUrl = "${baseUrl}live/$username/$password/${stream.streamId}.ts",
                            logoUrl = stream.streamIcon ?: "",
                            groupTitle = category.categoryName,
                            tvgId = stream.epgChannelId ?: "",
                            tvgName = stream.name,
                            sortOrder = allChannels.size
                        )
                    )
                }
            }

            channelDao.deleteChannelsBySource(sourceId)
            channelDao.insertChannels(allChannels)

            Result.success(allChannels.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
