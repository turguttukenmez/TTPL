package com.ttstream.plus.presentation.vod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.VodItem
import com.ttstream.plus.domain.usecase.vod.GetVodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VodUiState(
    val isLoading: Boolean = true,
    val items: List<VodItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val selected: String = "All",
    val error: String? = null
)

@HiltViewModel
class VodViewModel @Inject constructor(
    private val getVod: GetVodUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VodUiState())
    val uiState: StateFlow<VodUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getVod().collect { items ->
                val cats = listOf("All") +
                        items.map { it.genre }
                            .distinct()
                            .filter { it.isNotEmpty() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = items,
                        categories = cats
                    )
                }
            }
        }
    }

    fun filterCategory(cat: String) {
        _uiState.update { state ->
            val filtered = if (cat == "All") {
                state.items
            } else {
                state.items.filter { it.genre == cat }
            }
            state.copy(selected = cat, items = filtered)
        }
    }
}
