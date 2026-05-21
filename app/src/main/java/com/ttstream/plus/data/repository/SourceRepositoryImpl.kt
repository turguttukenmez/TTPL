package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.ChannelDao
import com.ttstream.plus.data.local.database.dao.SourceDao
import com.ttstream.plus.data.local.database.entity.ChannelEntity
import com.ttstream.plus.data.local.database.entity.SourceEntity
import com.ttstream.plus.data.remote.api.XtreamApi
import com.ttstream.plus.data.remote.dto.XtreamLiveStream
import com.ttstream.plus.data.remote.parser.M3UParser
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.repository.SourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

// Kaynak yönetimi repository implementasyonu
// StreamVault referans: çoklu kaynak desteği ve birleştirme
// Oxi-Test referans: basit ve hızlı kaynak yönetimi
@Singleton
class SourceRepositoryImpl @Inject constructor(
    private val sourceDao: SourceDao,
    private val channelDao: ChannelDao,
    private val m3uParser: M3UParser,
    private val okHttpClient: OkHttpClient,
    private val playlistMerger: PlaylistMerger
) : SourceRepository {

    override fun getAllSources(): Flow<List<Source>> =
        sourceDao.getAllSources().map { list -> list.map { it.toDomain() } }

    override suspend fun addSource(source: Source): Long {
        val id = sourceDao.insertSource(source.toEntity())
        // Ekleme sonrası kaynağı hemen yenile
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

    // Tüm kaynakları yenile
    suspend fun refreshAllSources(): Result<Unit> {
        return try {
            val sources = sourceDao.getAllSources().first()
            sources.forEach { entity ->
                refreshSource(entity.id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // M3U kaynağını yenile
    private suspend fun refreshM3u(entity: SourceEntity): Result<Unit> {
        return try {
            val request = Request.Builder().url(entity.url).build()
            val response = okHttpClient.newCall(request).execute()
            val content = response.body?.string()
                ?: return Result.failure(Exception("Empty response"))

            val channels = m3uParser.parse(content, entity.id)

            // Mevcut kanalları temizle ve yenilerini ekle
            channelDao.deleteChannelsBySource(entity.id)
            channelDao.insertChannels(channels.map { it.toEntity() })

            // Kaynağın güncellenme zamanını kaydet
            sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Xtream Codes kaynağını yenile
    private suspend fun refreshXtream(entity: SourceEntity): Result<Unit> {
        return try {
            val api = createXtreamApi(entity.url)

            // Kategorileri al
            val categories = api.getLiveCategories(
                username = entity.username,
                password = entity.password
            )

            if (categories.isEmpty()) {
                return Result.failure(Exception("No categories found"))
            }

            // Tüm kategorilerdeki kanalları topla
            val allChannels = mutableListOf<Channel>()

            categories.forEach { category ->
                val streams = api.getLiveStreams(
                    username = entity.username,
                    password = entity.password,
                    categoryId = category.categoryId
                )

                streams.forEach { stream ->
                    allChannels.add(
                        Channel(
                            sourceId = entity.id,
                            name = stream.name,
                            streamUrl = buildXtreamStreamUrl(entity, stream),
                            logoUrl = stream.streamIcon,
                            groupTitle = category.categoryName,
                            tvgId = stream.epgChannelId,
                            tvgName = stream.name,
                            sortOrder = allChannels.size
                        )
                    )
                }
            }

            // Veritabanını güncelle
            channelDao.deleteChannelsBySource(entity.id)
            channelDao.insertChannels(allChannels.map { it.toEntity() })
            sourceDao.updateSource(entity.copy(lastUpdated = System.currentTimeMillis()))

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Stalker Portal kaynağını yenile
    private suspend fun refreshStalker(entity: SourceEntity): Result<Unit> {
        return try {
            // Stalker Portal API entegrasyonu
            // MAC adresi tabanlı kimlik doğrulama ve kanal listesi çekme
            // TODO: Tam Stalker entegrasyonu implement edilecek

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Xtream API istemcisi oluştur
    private fun createXtreamApi(baseUrl: String): XtreamApi {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        val retrofit = Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(XtreamApi::class.java)
    }

    // Xtream stream URL'sini oluştur
    private fun buildXtreamStreamUrl(entity: SourceEntity, stream: XtreamLiveStream): String {
        val baseUrl = entity.url.trimEnd('/')
        return "$baseUrl/live/${entity.username}/${entity.password}/${stream.streamId}.ts"
    }

    /**
     * Tüm M3U kaynaklarını birleştirerek tek bir kanal listesi oluşturur.
     * StreamVault referans: çoklu M3U birleştirme özelliği
     */
    suspend fun mergeAllM3uSources(): Result<List<Channel>> {
        return try {
            val allSources = sourceDao.getAllSources().first()
            val m3uSources = allSources.filter { it.type == "m3u" && it.isActive }

            if (m3uSources.isEmpty()) {
                return Result.success(emptyList())
            }

            // Her M3U kaynağından kanalları topla
            val playlistsBySource = mutableMapOf<Long, List<Channel>>()

            m3uSources.forEach { source ->
                val channels = channelDao.getChannelsBySource(source.id)
                    .first()
                    .map { it.toDomain() }

                if (channels.isNotEmpty()) {
                    playlistsBySource[source.id] = channels
                }
            }

            // Playlistleri birleştir
            val mergedChannels = playlistMerger.mergePlaylists(playlistsBySource)
            Result.success(mergedChannels)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Hızlı birleştirme: mevcut kanalları yeni bir kaynaktan gelenlerle birleştirir.
     * Oxi-Test referans: basit ve hızlı güncelleme
     */
    suspend fun quickMergeChannels(existingSourceId: Long, newSourceId: Long): Result<List<Channel>> {
        return try {
            val existingChannels = channelDao.getChannelsBySource(existingSourceId)
                .first()
                .map { it.toDomain() }

            val newChannels = channelDao.getChannelsBySource(newSourceId)
                .first()
                .map { it.toDomain() }

            val mergedChannels = playlistMerger.quickMerge(existingChannels, newChannels)

            // Birleştirilmiş listeyi veritabanına kaydet
            channelDao.deleteChannelsBySource(existingSourceId)
            channelDao.insertChannels(mergedChannels.map { it.toEntity() })

            Result.success(mergedChannels)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Kaynağın aktiflik durumunu değiştir
    suspend fun toggleSourceActive(sourceId: Long) {
        val entity = sourceDao.getSourceById(sourceId) ?: return
        sourceDao.updateSource(entity.copy(isActive = !entity.isActive))
    }

    // Kaynağın son güncelleme zamanını kontrol et
    suspend fun needsUpdate(sourceId: Long, maxAgeHours: Long = 24): Boolean {
        val entity = sourceDao.getSourceById(sourceId) ?: return true
        val ageInHours = (System.currentTimeMillis() - entity.lastUpdated) / (1000 * 60 * 60)
        return ageInHours >= maxAgeHours
    }

    // Entity <-> Domain dönüşümleri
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