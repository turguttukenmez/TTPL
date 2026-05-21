package com.ttstream.plus.presentation.main

import androidx.lifecycle.ViewModel
import com.ttstream.plus.data.local.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// Ana ViewModel — tema ve genel uygulama durumu
@HiltViewModel
class MainViewModel @Inject constructor(
    private val prefs: AppPreferences
) : ViewModel() {

    val isDarkTheme: Flow<Boolean> = prefs.isDarkTheme
}