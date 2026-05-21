package com.ttstream.plus.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.usecase.channel.GetChannelsUseCase
import com.ttstream.plus.domain.usecase.channel.GetFavoritesUseCase
import com.ttstream.plus.domain.usecase.vod.GetSeriesUseCase
import com.ttstream.plus.domain.usecase.vod.GetVodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val featuredChannel: Channel? = null,
    val recentChannels: List<Channel> = emptyList(),
    val favoriteChannels: List<Channel> = emptyList(),
    val recentVod: List<VodItem> = emptyList(),
    val recentSeries: List<Series> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getChannels: GetChannelsUseCase,
    private val getFavorites: GetFavoritesUseCase,
    private val getVod: GetVodUseCase,
    private val getSeries: GetSeriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            combine(
                getChannels(),
                getFavorites(),
                getVod(),
                getSeries()
            ) { channels, favorites, vod, series ->
                HomeUiState(
                    isLoading = false,
                    featuredChannel = channels.firstOrNull(),
                    recentChannels = channels.take(20),
                    favoriteChannels = favorites.take(10),
                    recentVod = vod.take(20),
                    recentSeries = series.take(20)
                )
            }.catch { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
