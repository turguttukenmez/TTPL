package com.ttstream.plus.presentation.vod

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.repository.VodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VodDetailUiState(
    val isLoading: Boolean  = true,
    val vod      : VodItem? = null,
    val error    : String?  = null
)

@HiltViewModel
class VodDetailViewModel @Inject constructor(
    private val repo      : VodRepository,
    savedStateHandle      : SavedStateHandle
) : ViewModel() {

    private val vodId = savedStateHandle.get<Long>("vodId") ?: 0L

    private val _uiState = MutableStateFlow(VodDetailUiState())
    val uiState: StateFlow<VodDetailUiState> = _uiState.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            try {
                val vod = repo.getVodById(vodId)
                _uiState.update { it.copy(isLoading = false, vod = vod) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun saveProgress(position: Long) {
        viewModelScope.launch { repo.updateWatchPosition(vodId, position) }
    }
}