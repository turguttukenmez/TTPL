package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.EpgDao
import com.ttstream.plus.data.local.database.entity.EpgEntity
import com.ttstream.plus.data.remote.dto.EpgProgramDto
import com.ttstream.plus.data.remote.parser.XmltvParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton

// EPG verilerini yönetir, önbelleğe alır ve günceller
// StreamVault referans: çoklu EPG kaynağı ve akıllı önbellekleme
@Singleton
class EpgCacheManager @Inject constructor(
    private val epgDao: EpgDao,
    private val xmltvParser: XmltvParser,
    private val okHttpClient: OkHttpClient
) {
    // EPG verilerini arka planda periyodik olarak günceller
    fun scheduleEpgRefresh(epgUrls: List<String>) {
        CoroutineScope(Dispatchers.IO).launch {
            epgUrls.forEach { url ->
                try {
                    fetchAndCacheEpg(url)
                } catch (e: Exception) {
                    // Hata loglaması yapılabilir
                }
            }
        }
    }

    private suspend fun fetchAndCacheEpg(epgUrl: String) {
        val request = Request.Builder().url(epgUrl).build()
        val response = okHttpClient.newCall(request).execute()
        val bytes = response.body?.bytes() ?: return

        // GZIP sıkıştırmasını yönet
        val inputStream = try {
            GZIPInputStream(ByteArrayInputStream(bytes))
        } catch (e: Exception) {
            ByteArrayInputStream(bytes)
        }

        val programs = xmltvParser.parse(inputStream)
        cachePrograms(programs)
        cleanupOldPrograms()
    }

    private suspend fun cachePrograms(programs: List<EpgProgramDto>) {
        val entities = programs.map { dto ->
            EpgEntity(
                channelId = dto.channelId,
                title = dto.title,
                description = dto.description,
                startTime = dto.startTime,
                endTime = dto.endTime,
                category = dto.category,
                rating = dto.rating
            )
        }
        epgDao.insertPrograms(entities)
    }

    private suspend fun cleanupOldPrograms() {
        val cutoff = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L) // 7 gün
        epgDao.deleteOldPrograms(cutoff)
    }
}