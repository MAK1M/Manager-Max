package com.mak1m.managermax.presentation.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.data.local.datastore.SettingsKeys
import com.mak1m.managermax.data.local.datastore.edit
import com.mak1m.managermax.data.local.datastore.settingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val defaultPomodoroMinutes: Int = 25,
    val defaultShortBreakMinutes: Int = 5,
    val defaultLongBreakMinutes: Int = 15,
    val pomodorosBeforeLongBreak: Int = 4,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderTime: String = "09:00",
    val weeklyReviewEnabled: Boolean = false,
    val weeklyReviewDay: Int = 1, // Monday
    val isLoading: Boolean = true
)

enum class DarkMode {
    LIGHT, DARK, SYSTEM
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            context.settingsDataStore.data
                .catch { /* use defaults */ }
                .map { preferences ->
                    SettingsUiState(
                        darkMode = try {
                            DarkMode.valueOf(preferences[SettingsKeys.DARK_MODE] ?: "SYSTEM")
                        } catch (e: Exception) {
                            DarkMode.SYSTEM
                        },
                        notificationsEnabled = preferences[SettingsKeys.NOTIFICATIONS_ENABLED] ?: true,
                        soundEnabled = preferences[SettingsKeys.SOUND_ENABLED] ?: true,
                        vibrationEnabled = preferences[SettingsKeys.VIBRATION_ENABLED] ?: true,
                        defaultPomodoroMinutes = preferences[SettingsKeys.POMODORO_MINUTES] ?: 25,
                        defaultShortBreakMinutes = preferences[SettingsKeys.SHORT_BREAK_MINUTES] ?: 5,
                        defaultLongBreakMinutes = preferences[SettingsKeys.LONG_BREAK_MINUTES] ?: 15,
                        pomodorosBeforeLongBreak = preferences[SettingsKeys.POMODOROS_BEFORE_LONG_BREAK] ?: 4,
                        dailyReminderEnabled = preferences[SettingsKeys.DAILY_REMINDER_ENABLED] ?: false,
                        dailyReminderTime = preferences[SettingsKeys.DAILY_REMINDER_TIME] ?: "09:00",
                        weeklyReviewEnabled = preferences[SettingsKeys.WEEKLY_REVIEW_ENABLED] ?: false,
                        weeklyReviewDay = preferences[SettingsKeys.WEEKLY_REVIEW_DAY] ?: 1,
                        isLoading = false
                    )
                }
                .collect { settings ->
                    _uiState.value = settings
                }
        }
    }

    fun setDarkMode(mode: DarkMode) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.DARK_MODE] = mode.name
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.NOTIFICATIONS_ENABLED] = enabled
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.SOUND_ENABLED] = enabled
            }
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.VIBRATION_ENABLED] = enabled
            }
        }
    }

    fun setPomodoroMinutes(minutes: Int) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.POMODORO_MINUTES] = minutes.coerceIn(15, 60)
            }
        }
    }

    fun setShortBreakMinutes(minutes: Int) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.SHORT_BREAK_MINUTES] = minutes.coerceIn(3, 15)
            }
        }
    }

    fun setLongBreakMinutes(minutes: Int) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.LONG_BREAK_MINUTES] = minutes.coerceIn(10, 30)
            }
        }
    }

    fun setPomodorosBeforeLongBreak(count: Int) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.POMODOROS_BEFORE_LONG_BREAK] = count.coerceIn(2, 6)
            }
        }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.DAILY_REMINDER_ENABLED] = enabled
            }
        }
    }

    fun setDailyReminderTime(time: String) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.DAILY_REMINDER_TIME] = time
            }
        }
    }

    fun setWeeklyReviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.WEEKLY_REVIEW_ENABLED] = enabled
            }
        }
    }

    fun setWeeklyReviewDay(day: Int) {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.WEEKLY_REVIEW_DAY] = day
            }
        }
    }
}
