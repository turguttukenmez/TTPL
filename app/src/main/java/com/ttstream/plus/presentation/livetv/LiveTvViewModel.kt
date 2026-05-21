package com.ttstream.plus.presentation.livetv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Channel
import com.ttstream.plus.domain.model.EpgProgram
import com.ttstream.plus.domain.usecase.channel.GetChannelsUseCase
import com.ttstream.plus.domain.usecase.channel.ToggleFavoriteUseCase
import com.ttstream.plus.domain.usecase.epg.GetEpgUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveTvUiState(
    val isLoading: Boolean = true,
    val channels: List<Channel> = emptyList(),
    val filteredChannels: List<Channel> = emptyList(),
    val favoriteChannels: List<Channel> = emptyList(),
    val selectedChannel: Channel? = null,
    val currentProgram: EpgProgram? = null,
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val error: String? = null
)

@HiltViewModel
class LiveTvViewModel @Inject constructor(
    private val getChannels: GetChannelsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getEpg: GetEpgUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveTvUiState())
    val uiState: StateFlow<LiveTvUiState> = _uiState.asStateFlow()

    init {
        loadChannels()
    }

    fun loadChannels() {
        viewModelScope.launch {
            getChannels()
                .catch { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message)
                    }
                }
                .collect { channels ->
                    val categories = listOf("All") +
                        channels.map { it.groupTitle }
                            .distinct()
                            .filter { it.isNotEmpty() }
                            .sorted()
                    val favorites = channels.filter { it.isFavorite }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            channels = channels,
                            filteredChannels = channels,
                            favoriteChannels = favorites,
                            categories = categories
                        )
                    }
                }
        }
    }

    fun selectChannel(channel: Channel) {
        _uiState.update { it.copy(selectedChannel = channel) }
        if (channel.tvgId.isNotEmpty()) {
            viewModelScope.launch {
                getEpg(channel.tvgId)
                    .catch { }
                    .collect { programs ->
                        val current = programs.firstOrNull { prog ->
                            val now = System.currentTimeMillis()
                            prog.startTime <= now && prog.endTime > now
                        }
                        _uiState.update { it.copy(currentProgram = current) }
                    }
            }
        }
    }

    fun toggleFavorite(channelId: Long) {
        viewModelScope.launch {
            toggleFavorite.invoke(channelId)
        }
    }

    fun filterByCategory(category: String) {
        _uiState.update { state ->
            val filtered = if (category == "All") {
                state.channels
            } else {
                state.channels.filter { it.groupTitle == category }
            }
            state.copy(
                selectedCategory = category,
                filteredChannels = filtered
            )
        }
    }

    fun search(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isEmpty()) {
                state.channels
            } else {
                state.channels.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }
            state.copy(
                searchQuery = query,
                filteredChannels = filtered
            )
        }
    }
}
