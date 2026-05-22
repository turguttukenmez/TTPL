package com.ttstream.plus.presentation.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.usecase.source.AddSourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddSourceUiState(
    val isLoading  : Boolean = false,
    val saveSuccess: Boolean = false,
    val error      : String? = null
)

@HiltViewModel
class AddSourceViewModel @Inject constructor(
    private val addSourceUseCase: AddSourceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddSourceUiState())
    val uiState: StateFlow<AddSourceUiState> = _uiState.asStateFlow()

    fun addSource(source: Source) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                addSourceUseCase(source)
                _uiState.update { it.copy(isLoading = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error     = e.message ?: "Failed to add source"
                    )
                }
            }
        }
    }
}