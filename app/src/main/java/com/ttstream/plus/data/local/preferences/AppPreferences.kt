package com.ttstream.plus.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.ttstream.plus.core.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(Constants.PREFS_NAME)

// Kullanıcı tercihlerini DataStore ile saklar
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    // Anahtar tanımları
    companion object {
        val KEY_DARK_THEME   = booleanPreferencesKey(Constants.PREF_KEY_DARK_THEME)
        val KEY_LANGUAGE     = stringPreferencesKey(Constants.PREF_KEY_LANGUAGE)
        val KEY_PIN          = stringPreferencesKey(Constants.PREF_KEY_PIN)
        val KEY_PIN_ENABLED  = booleanPreferencesKey(Constants.PREF_KEY_PIN_ENABLED)
        val KEY_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }

    val isDarkTheme: Flow<Boolean> = dataStore.data
        .map { it[KEY_DARK_THEME] ?: true }

    val language: Flow<String> = dataStore.data
        .map { it[KEY_LANGUAGE] ?: "en" }

    val parentalPin: Flow<String> = dataStore.data
        .map { it[KEY_PIN] ?: "" }

    val isPinEnabled: Flow<Boolean> = dataStore.data
        .map { it[KEY_PIN_ENABLED] ?: false }

    val isFirstLaunch: Flow<Boolean> = dataStore.data
        .map { it[KEY_FIRST_LAUNCH] ?: true }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setLanguage(lang: String) {
        dataStore.edit { it[KEY_LANGUAGE] = lang }
    }

    suspend fun setParentalPin(pin: String) {
        dataStore.edit { it[KEY_PIN] = pin }
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_PIN_ENABLED] = enabled }
    }

    suspend fun setFirstLaunch(isFirst: Boolean) {
        dataStore.edit { it[KEY_FIRST_LAUNCH] = isFirst }
    }
}