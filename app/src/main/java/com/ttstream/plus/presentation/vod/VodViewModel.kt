package com.ttstream.plus.presentation.vod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.repository.VodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VodUiState(
    val isLoading: Boolean = true,
    val allItems: List<VodItem> = emptyList(),
    val filteredItems: List<VodItem> = emptyList(),
    val continueWatching: List<VodItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val error: String? = null
)

@HiltViewModel
class VodViewModel @Inject constructor(
    private val repo: VodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VodUiState())
    val uiState: StateFlow<VodUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repo.getAllVod(),
                repo.getContinueWatching()
            ) { all, cont ->
                val cats = listOf("All") + all
                    .map { it.genre }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                VodUiState(
                    isLoading = false,
                    allItems = all,
                    filteredItems = all,
                    continueWatching = cont,
                    categories = cats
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

    fun filterByCategory(cat: String) {
        _uiState.update { s ->
            val filtered = if (cat == "All") s.allItems
            else s.allItems.filter { it.genre == cat }
            s.copy(
                selectedCategory = cat,
                filteredItems = filtered,
                searchQuery = ""
            )
        }
    }

    fun search(query: String) {
        _uiState.update { s ->
            val filtered = if (query.isBlank()) s.allItems
            else s.allItems.filter {
                it.name.contains(query, true) ||
                it.description.contains(query, true) ||
                it.director.contains(query, true) ||
                it.cast.contains(query, true)
            }
            s.copy(searchQuery = query, filteredItems = filtered)
        }
    }
}
