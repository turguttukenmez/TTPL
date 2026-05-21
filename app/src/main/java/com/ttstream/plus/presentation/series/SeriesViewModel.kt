package com.ttstream.plus.presentation.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.usecase.vod.GetSeriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeriesUiState(
    val isLoading: Boolean = true,
    val series: List<Series> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class SeriesViewModel @Inject constructor(
    private val getSeries: GetSeriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SeriesUiState())
    val uiState: StateFlow<SeriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getSeries().collect { list ->
                _uiState.update {
                    it.copy(isLoading = false, series = list)
                }
            }
        }
    }
}
