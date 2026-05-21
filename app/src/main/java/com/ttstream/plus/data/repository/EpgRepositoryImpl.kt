package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.EpgDao
import com.ttstream.plus.data.local.database.entity.EpgEntity
import com.ttstream.plus.data.remote.parser.XmltvParser
import com.ttstream.plus.domain.model.EpgProgram
import com.ttstream.plus.domain.repository.EpgRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EpgRepositoryImpl @Inject constructor(
    private val epgDao      : EpgDao,
    private val xmltvParser : XmltvParser,
    private val okHttpClient: OkHttpClient
) : EpgRepository {

    override fun getProgramsForChannel(tvgId: String): Flow<List<EpgProgram>> =
        epgDao.getProgramsForChannel(tvgId).map { it.map { e -> e.toDomain() } }

    override fun getCurrentProgram(tvgId: String): Flow<EpgProgram?> =
        epgDao.getCurrentProgram(tvgId).map { it?.toDomain() }

    override suspend fun fetchEpg(epgUrl: String): Result<Unit> {
        return try {
            val request  = Request.Builder().url(epgUrl).build()
            val response = okHttpClient.newCall(request).execute()
            val bytes    = response.body?.bytes() ?: return Result.failure(Exception("Empty EPG"))

            // GZIP sıkıştırması varsa aç
            val inputStream = try {
                GZIPInputStream(ByteArrayInputStream(bytes))
            } catch (e: Exception) {
                ByteArrayInputStream(bytes)
            }

            val programs = xmltvParser.parse(inputStream)
            val entities = programs.map {
                EpgEntity(
                    channelId   = it.channelId,
                    title       = it.title,
                    description = it.description,
                    startTime   = it.startTime,
                    endTime     = it.endTime,
                    category    = it.category
                )
            }
            epgDao.insertPrograms(entities)
            epgDao.deleteOldPrograms(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun EpgEntity.toDomain() = EpgProgram(
        id          = id,
        channelId   = channelId,
        title       = title,
        description = description,
        startTime   = startTime,
        endTime     = endTime,
        category    = category,
        rating      = rating
    )
}