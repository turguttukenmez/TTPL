package com.ttstream.plus.presentation.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ttstream.plus.domain.model.Source
import com.ttstream.plus.domain.usecase.source.AddSourceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddSourceViewModel @Inject constructor(
    private val addSource: AddSourceUseCase
) : ViewModel() {

    fun addSource(source: Source) {
        viewModelScope.launch {
            addSource.invoke(source)
        }
    }
}
