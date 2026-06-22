package com.mak1m.managermax.service.timer

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.mak1m.managermax.service.notification.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class TimerState(
    val taskId: Long = -1,
    val taskTitle: String = "",
    val startTime: Long = 0,
    val elapsedTime: Long = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false
)

@AndroidEntryPoint
class TimeTrackingService : Service() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    inner class LocalBinder : Binder() {
        fun getService(): TimeTrackingService = this@TimeTrackingService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1)
                val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE) ?: ""
                if (taskId != -1L) {
                    startTimer(taskId, taskTitle)
                }
            }
            ACTION_PAUSE -> pauseTimer()
            ACTION_RESUME -> resumeTimer()
            ACTION_STOP -> stopTimer()
        }
        return START_STICKY
    }

    fun startTimer(taskId: Long, taskTitle: String) {
        // Stop any existing timer
        stopTimer()

        _timerState.value = TimerState(
            taskId = taskId,
            taskTitle = taskTitle,
            startTime = System.currentTimeMillis(),
            elapsedTime = 0,
            isRunning = true,
            isPaused = false
        )

        startTimerJob()
        updateNotification()
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            isRunning = false,
            isPaused = true
        )
        updateNotification()
    }

    fun resumeTimer() {
        _timerState.value = _timerState.value.copy(
            isRunning = true,
            isPaused = false
        )
        startTimerJob()
        updateNotification()
    }

    fun stopTimer(): TimerState {
        timerJob?.cancel()
        val finalState = _timerState.value
        _timerState.value = TimerState()
        notificationHelper.cancelTimerNotification()
        return finalState
    }

    private fun startTimerJob() {
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000)
                val currentState = _timerState.value
                if (currentState.isRunning) {
                    _timerState.value = currentState.copy(
                        elapsedTime = currentState.elapsedTime + 1000
                    )
                    updateNotification()
                }
            }
        }
    }

    private fun updateNotification() {
        val state = _timerState.value
        if (state.taskId != -1L) {
            notificationHelper.showTimerNotification(
                taskId = state.taskId,
                taskTitle = state.taskTitle,
                elapsedTime = formatDuration(state.elapsedTime),
                isRunning = state.isRunning
            )
        }
    }

    private fun formatDuration(millis: Long): String {
        val seconds = (millis / 1000) % 60
        val minutes = (millis / (1000 * 60)) % 60
        val hours = millis / (1000 * 60 * 60)

        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        notificationHelper.cancelTimerNotification()
    }

    companion object {
        const val ACTION_START = "action_start"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_RESUME = "action_resume"
        const val ACTION_STOP = "action_stop"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
    }
}