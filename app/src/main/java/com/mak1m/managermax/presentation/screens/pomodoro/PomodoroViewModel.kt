package com.mak1m.managermax.presentation.screens.pomodoro

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.data.local.datastore.SettingsKeys
import com.mak1m.managermax.data.local.datastore.edit
import com.mak1m.managermax.data.local.datastore.settingsDataStore
import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.model.PomodoroState
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.usecase.pomodoro.CreatePomodoroSessionUseCase
import com.mak1m.managermax.domain.usecase.pomodoro.GetTodayPomodoroSessionsUseCase
import com.mak1m.managermax.domain.usecase.pomodoro.UpdatePomodoroSessionUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import com.mak1m.managermax.service.notification.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class PomodoroUiState(
    val currentPhase: PomodoroPhase = PomodoroPhase.WORK,
    val timeRemaining: Long = 25 * 60 * 1000L, // 25 minutes in millis
    val totalTime: Long = 25 * 60 * 1000L,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val completedPomodoros: Int = 0,
    val todayPomodoros: Int = 0,
    val selectedTask: Task? = null,
    val availableTasks: List<Task> = emptyList(),
    val currentSession: PomodoroSession? = null,
    val settings: PomodoroSettings = PomodoroSettings(),
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class PomodoroPhase {
    WORK, SHORT_BREAK, LONG_BREAK
}

data class PomodoroSettings(
    val workDuration: Long = 25 * 60 * 1000L,
    val shortBreakDuration: Long = 5 * 60 * 1000L,
    val longBreakDuration: Long = 15 * 60 * 1000L,
    val pomodorosBeforeLongBreak: Int = 4,
    val autoStartBreaks: Boolean = true,
    val autoStartWork: Boolean = false
)

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val createPomodoroSessionUseCase: CreatePomodoroSessionUseCase,
    private val updatePomodoroSessionUseCase: UpdatePomodoroSessionUseCase,
    private val getTodayPomodoroSessionsUseCase: GetTodayPomodoroSessionsUseCase,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadSettings()
        loadTasks()
        loadTodaySessions()
        restoreTimerState()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            context.settingsDataStore.data
                .catch { /* use defaults */ }
                .collect { preferences ->
                    val workMinutes = preferences[SettingsKeys.POMODORO_MINUTES] ?: 25
                    val shortBreakMinutes = preferences[SettingsKeys.SHORT_BREAK_MINUTES] ?: 5
                    val longBreakMinutes = preferences[SettingsKeys.LONG_BREAK_MINUTES] ?: 15
                    val pomodorosBeforeLongBreak = preferences[SettingsKeys.POMODOROS_BEFORE_LONG_BREAK] ?: 4

                    val newSettings = PomodoroSettings(
                        workDuration = workMinutes * 60 * 1000L,
                        shortBreakDuration = shortBreakMinutes * 60 * 1000L,
                        longBreakDuration = longBreakMinutes * 60 * 1000L,
                        pomodorosBeforeLongBreak = pomodorosBeforeLongBreak,
                        autoStartBreaks = _uiState.value.settings.autoStartBreaks,
                        autoStartWork = _uiState.value.settings.autoStartWork
                    )

                    val currentSettings = _uiState.value.settings
                    _uiState.value = _uiState.value.copy(settings = newSettings)

                    // Only reset timer if not running and settings changed
                    if (!_uiState.value.isRunning && !_uiState.value.isPaused &&
                        currentSettings.workDuration != newSettings.workDuration) {
                        resetTimer()
                    }
                }
        }
    }

    private fun loadTasks() {
        viewModelScope.launch {
            getTasksUseCase()
                .catch { /* ignore */ }
                .collect { tasks ->
                    // Filter tasks that are suitable for Pomodoro
                    val pomodoroTasks = tasks.filter {
                        it.type == TaskType.POMODORO || it.type == TaskType.STANDARD
                    }
                    _uiState.value = _uiState.value.copy(availableTasks = pomodoroTasks)
                }
        }
    }

    private fun loadTodaySessions() {
        viewModelScope.launch {
            getTodayPomodoroSessionsUseCase()
                .catch { /* ignore */ }
                .collect { sessions ->
                    val completed = sessions.count { it.state == PomodoroState.COMPLETED }
                    _uiState.value = _uiState.value.copy(todayPomodoros = completed)
                }
        }
    }

    private fun restoreTimerState() {
        viewModelScope.launch {
            try {
                val preferences = context.settingsDataStore.data.first()
                val isRunning = preferences[SettingsKeys.POMODORO_IS_RUNNING] ?: false
                val isPaused = preferences[SettingsKeys.POMODORO_IS_PAUSED] ?: false
                val timeRemaining = preferences[SettingsKeys.POMODORO_TIME_REMAINING] ?: 0L
                val totalTime = preferences[SettingsKeys.POMODORO_TOTAL_TIME] ?: 0L
                val currentPhaseStr = preferences[SettingsKeys.POMODORO_CURRENT_PHASE] ?: PomodoroPhase.WORK.name
                val completedCount = preferences[SettingsKeys.POMODORO_COMPLETED_COUNT] ?: 0
                val startTimestamp = preferences[SettingsKeys.POMODORO_START_TIMESTAMP] ?: 0L

                if (timeRemaining > 0 && totalTime > 0) {
                    val currentPhase = try {
                        PomodoroPhase.valueOf(currentPhaseStr)
                    } catch (e: Exception) {
                        PomodoroPhase.WORK
                    }

                    // Calculate actual time remaining if timer was running
                    val actualTimeRemaining = if (isRunning && startTimestamp > 0) {
                        val elapsed = System.currentTimeMillis() - startTimestamp
                        (timeRemaining - elapsed).coerceAtLeast(0)
                    } else {
                        timeRemaining
                    }

                    if (actualTimeRemaining > 0) {
                        _uiState.value = _uiState.value.copy(
                            currentPhase = currentPhase,
                            timeRemaining = actualTimeRemaining,
                            totalTime = totalTime,
                            isRunning = false, // Always start paused, user can resume
                            isPaused = isRunning || isPaused,
                            completedPomodoros = completedCount
                        )
                    }
                }
            } catch (e: Exception) {
                // Ignore restore errors, use defaults
            }
        }
    }

    private fun saveTimerState() {
        viewModelScope.launch {
            val state = _uiState.value
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.POMODORO_IS_RUNNING] = state.isRunning
                preferences[SettingsKeys.POMODORO_IS_PAUSED] = state.isPaused
                preferences[SettingsKeys.POMODORO_TIME_REMAINING] = state.timeRemaining
                preferences[SettingsKeys.POMODORO_TOTAL_TIME] = state.totalTime
                preferences[SettingsKeys.POMODORO_CURRENT_PHASE] = state.currentPhase.name
                preferences[SettingsKeys.POMODORO_COMPLETED_COUNT] = state.completedPomodoros
                preferences[SettingsKeys.POMODORO_START_TIMESTAMP] = if (state.isRunning) System.currentTimeMillis() else 0L
            }
        }
    }

    private fun clearTimerState() {
        viewModelScope.launch {
            context.settingsDataStore.edit { preferences ->
                preferences[SettingsKeys.POMODORO_IS_RUNNING] = false
                preferences[SettingsKeys.POMODORO_IS_PAUSED] = false
                preferences[SettingsKeys.POMODORO_TIME_REMAINING] = 0L
                preferences[SettingsKeys.POMODORO_TOTAL_TIME] = 0L
                preferences[SettingsKeys.POMODORO_CURRENT_PHASE] = PomodoroPhase.WORK.name
                preferences[SettingsKeys.POMODORO_COMPLETED_COUNT] = 0
                preferences[SettingsKeys.POMODORO_START_TIMESTAMP] = 0L
            }
        }
    }

    fun selectTask(task: Task?) {
        _uiState.value = _uiState.value.copy(selectedTask = task)
    }

    fun startTimer() {
        val state = _uiState.value

        if (!state.isRunning && !state.isPaused) {
            // Starting new session
            viewModelScope.launch {
                val session = PomodoroSession(
                    id = 0,
                    taskId = state.selectedTask?.id,
                    startTime = System.currentTimeMillis(),
                    endTime = null,
                    duration = state.settings.workDuration,
                    state = PomodoroState.RUNNING,
                    completedPomodoros = 0
                )
                val sessionId = createPomodoroSessionUseCase(session)
                _uiState.value = _uiState.value.copy(
                    currentSession = session.copy(id = sessionId),
                    isRunning = true,
                    isPaused = false
                )
                saveTimerState()
            }
        } else if (state.isPaused) {
            // Resuming
            _uiState.value = state.copy(isRunning = true, isPaused = false)
            saveTimerState()
        }

        startCountdown()
        showOngoingNotification()
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(isRunning = false, isPaused = true)

        // Update session state
        _uiState.value.currentSession?.let { session ->
            viewModelScope.launch {
                updatePomodoroSessionUseCase(session.copy(state = PomodoroState.PAUSED))
            }
        }

        saveTimerState()
        showOngoingNotification()
    }

    fun stopTimer() {
        timerJob?.cancel()

        // Mark session as interrupted
        _uiState.value.currentSession?.let { session ->
            viewModelScope.launch {
                updatePomodoroSessionUseCase(
                    session.copy(
                        endTime = System.currentTimeMillis(),
                        state = PomodoroState.INTERRUPTED
                    )
                )
            }
        }

        notificationHelper.cancelPomodoroNotification()
        clearTimerState()
        resetTimer()
    }

    fun skipPhase() {
        timerJob?.cancel()
        onPhaseComplete()
    }

    private var saveCounter = 0

    private fun startCountdown() {
        timerJob?.cancel()
        saveCounter = 0
        timerJob = viewModelScope.launch {
            // Show notification immediately when starting
            showOngoingNotification()

            while (isActive && _uiState.value.timeRemaining > 0) {
                delay(1000)
                val currentState = _uiState.value
                if (currentState.isRunning) {
                    val newTimeRemaining = currentState.timeRemaining - 1000
                    _uiState.value = currentState.copy(timeRemaining = newTimeRemaining)

                    // Update notification every second for accurate display
                    showOngoingNotification()

                    // Save state every 10 seconds to persist across app restarts
                    saveCounter++
                    if (saveCounter >= 10) {
                        saveCounter = 0
                        saveTimerState()
                    }
                }
            }

            if (_uiState.value.timeRemaining <= 0) {
                onPhaseComplete()
            }
        }
    }

    private fun onPhaseComplete() {
        val state = _uiState.value

        when (state.currentPhase) {
            PomodoroPhase.WORK -> {
                // Complete the work phase
                val newCompletedCount = state.completedPomodoros + 1

                // Update session
                state.currentSession?.let { session ->
                    viewModelScope.launch {
                        updatePomodoroSessionUseCase(
                            session.copy(
                                endTime = System.currentTimeMillis(),
                                state = PomodoroState.COMPLETED,
                                completedPomodoros = newCompletedCount
                            )
                        )
                    }
                }

                // Update task's completed pomodoros and time spent
                state.selectedTask?.let { task ->
                    viewModelScope.launch {
                        val updatedTask = task.copy(
                            completedPomodoros = task.completedPomodoros + 1,
                            timeSpentMs = task.timeSpentMs + state.settings.workDuration,
                            updatedAt = System.currentTimeMillis()
                        )
                        updateTaskUseCase(updatedTask)
                        // Update selected task in UI state
                        _uiState.value = _uiState.value.copy(selectedTask = updatedTask)
                    }
                }

                // Determine next break type
                val nextPhase = if (newCompletedCount % state.settings.pomodorosBeforeLongBreak == 0) {
                    PomodoroPhase.LONG_BREAK
                } else {
                    PomodoroPhase.SHORT_BREAK
                }

                val breakDuration = if (nextPhase == PomodoroPhase.LONG_BREAK) {
                    state.settings.longBreakDuration
                } else {
                    state.settings.shortBreakDuration
                }

                _uiState.value = state.copy(
                    currentPhase = nextPhase,
                    timeRemaining = breakDuration,
                    totalTime = breakDuration,
                    completedPomodoros = newCompletedCount,
                    currentSession = null,
                    isRunning = state.settings.autoStartBreaks,
                    isPaused = !state.settings.autoStartBreaks
                )

                saveTimerState()

                notificationHelper.showPomodoroNotification(
                    sessionId = 0,
                    title = "Pomodoro Complete!",
                    message = "Time for a ${if (nextPhase == PomodoroPhase.LONG_BREAK) "long" else "short"} break"
                )

                if (state.settings.autoStartBreaks) {
                    startCountdown()
                }
            }

            PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> {
                // Break complete, start work phase
                _uiState.value = state.copy(
                    currentPhase = PomodoroPhase.WORK,
                    timeRemaining = state.settings.workDuration,
                    totalTime = state.settings.workDuration,
                    isRunning = state.settings.autoStartWork,
                    isPaused = !state.settings.autoStartWork
                )

                saveTimerState()

                if (state.settings.autoStartWork) {
                    // Auto-starting work, just start countdown without extra notification
                    viewModelScope.launch {
                        val session = PomodoroSession(
                            id = 0,
                            taskId = state.selectedTask?.id,
                            startTime = System.currentTimeMillis(),
                            endTime = null,
                            duration = state.settings.workDuration,
                            state = PomodoroState.RUNNING,
                            completedPomodoros = 0
                        )
                        val sessionId = createPomodoroSessionUseCase(session)
                        _uiState.value = _uiState.value.copy(
                            currentSession = session.copy(id = sessionId)
                        )
                        saveTimerState()
                    }
                    startCountdown()
                    showOngoingNotification()
                } else {
                    notificationHelper.showPomodoroNotification(
                        sessionId = 0,
                        title = "Break Over!",
                        message = "Ready to focus again?"
                    )
                }
            }
        }
    }

    private fun resetTimer() {
        val settings = _uiState.value.settings
        _uiState.value = _uiState.value.copy(
            currentPhase = PomodoroPhase.WORK,
            timeRemaining = settings.workDuration,
            totalTime = settings.workDuration,
            isRunning = false,
            isPaused = false,
            currentSession = null
        )
    }

    private fun showOngoingNotification() {
        val state = _uiState.value
        val minutes = (state.timeRemaining / (1000 * 60)).toInt()
        val seconds = ((state.timeRemaining % (1000 * 60)) / 1000).toInt()

        val phaseText = when (state.currentPhase) {
            PomodoroPhase.WORK -> "Focus Time"
            PomodoroPhase.SHORT_BREAK -> "Short Break"
            PomodoroPhase.LONG_BREAK -> "Long Break"
        }

        notificationHelper.showPomodoroNotification(
            sessionId = state.currentSession?.id ?: 0,
            title = phaseText,
            message = String.format("%02d:%02d remaining", minutes, seconds),
            isOngoing = true,
            progress = ((state.totalTime - state.timeRemaining) / 1000).toInt(),
            maxProgress = (state.totalTime / 1000).toInt()
        )
    }

    fun updateSettings(settings: PomodoroSettings) {
        _uiState.value = _uiState.value.copy(settings = settings)
        if (!_uiState.value.isRunning && !_uiState.value.isPaused) {
            resetTimer()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
