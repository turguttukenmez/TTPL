package com.ttstream.plus.presentation.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Series
import com.ttstream.plus.domain.repository.VodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeriesUiState(
    val isLoading      : Boolean      = true,
    val allSeries      : List<Series> = emptyList(),
    val filteredSeries : List<Series> = emptyList(),
    val categories     : List<String> = emptyList(),
    val selectedCategory: String      = "All",
    val searchQuery    : String       = "",
    val error          : String?      = null
)

@HiltViewModel
class SeriesViewModel @Inject constructor(
    private val repo: VodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SeriesUiState())
    val uiState: StateFlow<SeriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllSeries()
                .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { list ->
                    val cats = listOf("All") + list.map { it.genre }
                        .filter { it.isNotBlank() }.distinct().sorted()
                    _uiState.update {
                        it.copy(
                            isLoading       = false,
                            allSeries       = list,
                            filteredSeries  = list,
                            categories      = cats
                        )
                    }
                }
        }
    }

    fun filterByCategory(cat: String) {
        _uiState.update { s ->
            val filtered = if (cat == "All") s.allSeries
            else s.allSeries.filter { it.genre == cat }
            s.copy(selectedCategory = cat, filteredSeries = filtered, searchQuery = "")
        }
    }

    fun search(query: String) {
        _uiState.update { s ->
            val filtered = if (query.isBlank()) s.allSeries
            else s.allSeries.filter {
                it.name.contains(query, true) || it.description.contains(query, true)
            }
            s.copy(searchQuery = query, filteredSeries = filtered)
        }
    }
}