package com.ttstream.plus.presentation.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.usecase.source.GetSourcesUseCase
import com.ttstream.plus.domain.usecase.source.RefreshSourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SourcesUiState(
    val isLoading: Boolean      = true,
    val sources  : List<Source> = emptyList(),
    val error    : String?      = null
)

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val getSources    : GetSourcesUseCase,
    private val refreshSource : RefreshSourceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SourcesUiState())
    val uiState: StateFlow<SourcesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getSources().collect { list ->
                _uiState.update { it.copy(isLoading = false, sources = list) }
            }
        }
    }

    fun refresh(sourceId: Long) {
        viewModelScope.launch {
            refreshSource(sourceId).onFailure { e ->
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}