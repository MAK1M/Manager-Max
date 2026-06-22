package com.mak1m.managermax.presentation.screens.timer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TimeSession
import com.mak1m.managermax.domain.usecase.task.GetTaskByIdUseCase
import com.mak1m.managermax.domain.usecase.timetracking.CreateTimeSessionUseCase
import com.mak1m.managermax.domain.usecase.timetracking.GetTimeSessionsForTaskUseCase
import com.mak1m.managermax.service.timer.TimeTrackingService
import com.mak1m.managermax.service.timer.TimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TimerUiState(
    val task: Task? = null,
    val timerState: TimerState = TimerState(),
    val todaySessions: List<TimeSession> = emptyList(),
    val totalTimeToday: Long = 0,
    val isServiceBound: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class TimerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val getTaskByIdUseCase: GetTaskByIdUseCase,
    private val getTimeSessionsForTaskUseCase: GetTimeSessionsForTaskUseCase,
    private val createTimeSessionUseCase: CreateTimeSessionUseCase
) : ViewModel() {

    private val taskId: Long = checkNotNull(savedStateHandle["taskId"])

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerService: TimeTrackingService? = null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as TimeTrackingService.LocalBinder
            timerService = binder.getService()
            _uiState.value = _uiState.value.copy(isServiceBound = true)

            viewModelScope.launch {
                timerService?.timerState?.collect { state ->
                    _uiState.value = _uiState.value.copy(timerState = state)
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            timerService = null
            _uiState.value = _uiState.value.copy(isServiceBound = false)
        }
    }

    init {
        loadTask()
        loadSessions()
        bindService()
    }

    private fun loadTask() {
        viewModelScope.launch {
            getTaskByIdUseCase(taskId)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { task ->
                    _uiState.value = _uiState.value.copy(
                        task = task,
                        isLoading = false
                    )
                }
        }
    }

    private fun loadSessions() {
        viewModelScope.launch {
            getTimeSessionsForTaskUseCase(taskId)
                .catch { /* ignore */ }
                .collect { sessions ->
                    val totalTime = sessions.sumOf { it.duration }
                    _uiState.value = _uiState.value.copy(
                        todaySessions = sessions.take(10),
                        totalTimeToday = totalTime
                    )
                }
        }
    }

    private fun bindService() {
        val intent = Intent(context, TimeTrackingService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun startTimer() {
        val task = _uiState.value.task ?: return

        val intent = Intent(context, TimeTrackingService::class.java).apply {
            action = TimeTrackingService.ACTION_START
            putExtra(TimeTrackingService.EXTRA_TASK_ID, task.id)
            putExtra(TimeTrackingService.EXTRA_TASK_TITLE, task.title)
        }
        context.startService(intent)
    }

    fun pauseTimer() {
        val intent = Intent(context, TimeTrackingService::class.java).apply {
            action = TimeTrackingService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun resumeTimer() {
        val intent = Intent(context, TimeTrackingService::class.java).apply {
            action = TimeTrackingService.ACTION_RESUME
        }
        context.startService(intent)
    }

    fun stopTimer() {
        val state = timerService?.stopTimer()
        if (state != null && state.elapsedTime > 0) {
            saveSession(state)
        }
    }

    private fun saveSession(state: TimerState) {
        viewModelScope.launch {
            val session = TimeSession(
                id = 0,
                taskId = state.taskId,
                startTime = state.startTime,
                endTime = System.currentTimeMillis(),
                duration = state.elapsedTime,
                notes = null
            )
            createTimeSessionUseCase(session)
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            context.unbindService(serviceConnection)
        } catch (e: Exception) {
            // Service not bound
        }
    }
}
