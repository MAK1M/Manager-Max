package com.mak1m.managermax.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore

// Re-export edit function for use by ViewModels
suspend fun DataStore<Preferences>.edit(
    transform: suspend (MutablePreferences) -> Unit
): Preferences = this.updateData { preferences ->
    preferences.toMutablePreferences().apply { transform(this) }
}

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object SettingsKeys {
    val DARK_MODE = stringPreferencesKey("dark_mode")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val POMODORO_MINUTES = intPreferencesKey("pomodoro_minutes")
    val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
    val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
    val POMODOROS_BEFORE_LONG_BREAK = intPreferencesKey("pomodoros_before_long_break")
    val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
    val DAILY_REMINDER_TIME = stringPreferencesKey("daily_reminder_time")
    val WEEKLY_REVIEW_ENABLED = booleanPreferencesKey("weekly_review_enabled")
    val WEEKLY_REVIEW_DAY = intPreferencesKey("weekly_review_day")

    // Pomodoro timer state persistence
    val POMODORO_IS_RUNNING = booleanPreferencesKey("pomodoro_is_running")
    val POMODORO_IS_PAUSED = booleanPreferencesKey("pomodoro_is_paused")
    val POMODORO_TIME_REMAINING = longPreferencesKey("pomodoro_time_remaining")
    val POMODORO_TOTAL_TIME = longPreferencesKey("pomodoro_total_time")
    val POMODORO_CURRENT_PHASE = stringPreferencesKey("pomodoro_current_phase")
    val POMODORO_COMPLETED_COUNT = intPreferencesKey("pomodoro_completed_count")
    val POMODORO_START_TIMESTAMP = longPreferencesKey("pomodoro_start_timestamp")
}
