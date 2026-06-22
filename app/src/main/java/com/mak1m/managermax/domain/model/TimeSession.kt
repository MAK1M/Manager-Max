package com.mak1m.managermax.domain.model

data class TimeSession(
    val id: Long = 0,
    val taskId: Long,
    val startTime: Long,
    val endTime: Long? = null,
    val duration: Long = 0,
    val notes: String? = null,
    val isPomodoro: Boolean = false,
    val pomodoroType: PomodoroPhase? = null
) {
    val isActive: Boolean
        get() = endTime == null

    val actualDuration: Long
        get() = if (isActive) {
            System.currentTimeMillis() - startTime
        } else {
            duration
        }
}
