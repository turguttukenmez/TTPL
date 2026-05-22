package com.ttstream.plus.data.repository

import com.ttstream.plus.data.local.database.dao.SeriesDao
import com.ttstream.plus.data.local.database.dao.VodDao
import com.ttstream.plus.data.local.database.entity.EpisodeEntity
import com.ttstream.plus.data.local.database.entity.SeriesEntity
import com.ttstream.plus.data.local.database.entity.VodEntity
import com.ttstream.plus.domain.model.*
import com.ttstream.plus.domain.repository.VodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VodRepositoryImpl @Inject constructor(
    private val vodDao   : VodDao,
    private val seriesDao: SeriesDao
) : VodRepository {

    override fun getAllVod(): Flow<List<VodItem>> =
        vodDao.getAllVod().map { it.map { e -> e.toDomain() } }

    override fun getVodByCategory(category: String): Flow<List<VodItem>> =
        vodDao.getVodByGenre(category).map { it.map { e -> e.toDomain() } }

    override fun getContinueWatching(): Flow<List<VodItem>> =
        vodDao.getContinueWatching().map { it.map { e -> e.toDomain() } }

    override fun getAllSeries(): Flow<List<Series>> =
        seriesDao.getAllSeries().map { it.map { e -> e.toDomain() } }

    override fun searchVod(query: String): Flow<List<VodItem>> =
        vodDao.searchVod(query).map { it.map { e -> e.toDomain() } }

    override fun searchSeries(query: String): Flow<List<Series>> =
        seriesDao.searchSeries(query).map { it.map { e -> e.toDomain() } }

    override suspend fun getVodById(id: Long): VodItem? =
        vodDao.getVodById(id)?.toDomain()

    override suspend fun getSeriesById(id: Long): Series? {
        val entity   = seriesDao.getSeriesById(id) ?: return null
        // Bölümleri bir kere çek (suspend context)
        return entity.toDomain()
    }

    override suspend fun getEpisodesForSeries(seriesId: Long): List<Episode> =
        emptyList() // Flow versiyonu aşağıda

    fun getEpisodesFlow(seriesId: Long): Flow<List<Episode>> =
        seriesDao.getEpisodes(seriesId).map { it.map { e -> e.toDomain() } }

    override suspend fun updateWatchPosition(vodId: Long, position: Long) {
        val watched = position > 0
        vodDao.updateProgress(vodId, position, watched)
    }

    override suspend fun updateEpisodeProgress(episodeId: Long, position: Long) {
        seriesDao.updateEpisodeProgress(episodeId, position, position > 0)
    }

    // Mapper'lar
    private fun VodEntity.toDomain() = VodItem(
        id            = id,   sourceId  = sourceId, name      = name,
        streamUrl     = streamUrl, posterUrl = posterUrl, backdropUrl = backdropUrl,
        description   = description, genre = genre, year = year,
        rating        = rating, duration = duration, director = director,
        cast          = cast,  language = language, country = country,
        watchPosition = watchPosition, isWatched = isWatched
    )

    private fun SeriesEntity.toDomain() = Series(
        id          = id, sourceId = sourceId, name    = name,
        posterUrl   = posterUrl, backdropUrl = backdropUrl,
        description = description, genre = genre, year = year,
        rating      = rating, director = director, cast = cast,
        language    = language, country = country
    )

    private fun EpisodeEntity.toDomain() = Episode(
        id            = id, seriesId = seriesId, season = season,
        episode       = episode, title = title, description = description,
        streamUrl     = streamUrl, thumbnailUrl = thumbnailUrl,
        duration      = duration, watchPosition = watchPosition, isWatched = isWatched
    )
}