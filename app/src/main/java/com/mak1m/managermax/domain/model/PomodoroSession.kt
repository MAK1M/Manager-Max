package com.mak1m.managermax.domain.model

data class PomodoroSession(
    val id: Long = 0,
    val taskId: Long?,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val duration: Long = 25 * 60 * 1000L,           // 25 минут
    val workDurationMs: Long = 25 * 60 * 1000L,      // 25 минут
    val shortBreakDurationMs: Long = 5 * 60 * 1000L, // 5 минут
    val longBreakDurationMs: Long = 15 * 60 * 1000L, // 15 минут
    val completedCycles: Int = 0,
    val completedPomodoros: Int = 0,
    val totalCycles: Int = 4,
    val state: PomodoroState = PomodoroState.IDLE,
    val currentPhaseRemainingMs: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isActive: Boolean
        get() = state != PomodoroState.IDLE && state != PomodoroState.COMPLETED

    val currentPhaseDuration: Long
        get() = when (state) {
            PomodoroState.WORKING, PomodoroState.RUNNING -> workDurationMs
            PomodoroState.SHORT_BREAK -> shortBreakDurationMs
            PomodoroState.LONG_BREAK -> longBreakDurationMs
            else -> workDurationMs
        }

    val progress: Float
        get() = if (currentPhaseDuration > 0) {
            1f - (currentPhaseRemainingMs.toFloat() / currentPhaseDuration)
        } else 0f

    val shouldTakeLongBreak: Boolean
        get() = completedCycles > 0 && completedCycles % totalCycles == 0
}
