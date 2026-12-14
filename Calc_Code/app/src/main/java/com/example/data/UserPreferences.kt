package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {
    companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        val ACCENT_THEME_KEY = stringPreferencesKey("accent_theme") // "Indigo", "Emerald", "Sunset", "Violet"
        val TIME_FORMAT_24_KEY = booleanPreferencesKey("time_format_24")
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[DARK_MODE_KEY] ?: true }

    val accentThemeFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[ACCENT_THEME_KEY] ?: "Indigo" }

    val timeFormat24Flow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[TIME_FORMAT_24_KEY] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
    }

    suspend fun setAccentTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCENT_THEME_KEY] = theme
        }
    }

    suspend fun setTimeFormat24(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TIME_FORMAT_24_KEY] = enabled
        }
    }
}
