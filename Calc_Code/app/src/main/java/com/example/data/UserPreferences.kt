package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {
    companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        val ACCENT_THEME_KEY = stringPreferencesKey("accent_theme") // "Cobalt", "Indigo", "Emerald", "Sunset"
        val TIME_FORMAT_24_KEY = booleanPreferencesKey("time_format_24")
        val NOTIFICATIONS_KEY = booleanPreferencesKey("birthday_notifications")
        val REMINDER_HOUR_KEY = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE_KEY = intPreferencesKey("reminder_minute")
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[DARK_MODE_KEY] ?: true }

    val accentThemeFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[ACCENT_THEME_KEY] ?: "Cobalt" }

    val timeFormat24Flow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[TIME_FORMAT_24_KEY] ?: false }

    val notificationsFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[NOTIFICATIONS_KEY] ?: true }

    /** The default birthday alarm time, 09:00 until the user picks another. */
    val reminderHourFlow: Flow<Int> = context.dataStore.data
        .map { preferences -> preferences[REMINDER_HOUR_KEY] ?: 9 }

    val reminderMinuteFlow: Flow<Int> = context.dataStore.data
        .map { preferences -> preferences[REMINDER_MINUTE_KEY] ?: 0 }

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

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_KEY] = enabled
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_HOUR_KEY] = hour.coerceIn(0, 23)
            preferences[REMINDER_MINUTE_KEY] = minute.coerceIn(0, 59)
        }
    }
}
