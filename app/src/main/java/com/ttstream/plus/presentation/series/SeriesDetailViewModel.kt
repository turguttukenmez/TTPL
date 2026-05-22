package com.ttstream.plus.presentation.series

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.data.repository.VodRepositoryImpl
import com.ttstream.plus.domain.model.Episode
import com.ttstream.plus.domain.model.Season
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.repository.VodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeriesDetailUiState(
    val isLoading     : Boolean       = true,
    val series        : Series?       = null,
    val episodes      : List<Episode> = emptyList(),
    val seasons       : List<Season>  = emptyList(),
    val selectedSeason: Int           = 1,
    val error         : String?       = null
)

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val repo         : VodRepository,
    private val repoImpl     : VodRepositoryImpl,
    savedStateHandle         : SavedStateHandle
) : ViewModel() {

    private val seriesId = savedStateHandle.get<Long>("seriesId") ?: 0L

    private val _uiState = MutableStateFlow(SeriesDetailUiState())
    val uiState: StateFlow<SeriesDetailUiState> = _uiState.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            try {
                val series = repo.getSeriesById(seriesId)
                _uiState.update { it.copy(series = series) }

                // Bölümleri reaktif olarak dinle
                repoImpl.getEpisodesFlow(seriesId).collect { episodes ->
                    val seasons = episodes
                        .groupBy { it.season }
                        .map { (seasonNum, eps) ->
                            Season(number = seasonNum, episodes = eps.sortedBy { it.episode })
                        }
                        .sortedBy { it.number }

                    val defaultSeason = seasons.firstOrNull()?.number ?: 1
                    _uiState.update {
                        it.copy(
                            isLoading      = false,
                            episodes       = episodes,
                            seasons        = seasons,
                            selectedSeason = if (it.selectedSeason == 1 && seasons.isNotEmpty())
                                defaultSeason else it.selectedSeason
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun selectSeason(season: Int) {
        _uiState.update { it.copy(selectedSeason = season) }
    }

    fun saveEpisodeProgress(episodeId: Long, position: Long) {
        viewModelScope.launch { repo.updateEpisodeProgress(episodeId, position) }
    }
}