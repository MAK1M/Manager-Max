package com.mak1m.managermax.domain.model

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val categoryId: Long? = null,
    val priority: Priority = Priority.NONE,
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val type: TaskType = TaskType.STANDARD,
    val status: TaskStatus = TaskStatus.TODO,
    val triggerDateTime: Long? = null,
    val timeSpentMs: Long = 0,
    val isPaused: Boolean = false,
    val lastResumedAt: Long? = null,
    // Pomodoro fields
    val estimatedPomodoros: Int? = null,
    val completedPomodoros: Int = 0,
    // Recurring fields
    val isRecurring: Boolean = false,
    val recurringPattern: String? = null,
    // GTD fields
    val gtdContext: String? = null,
    val gtdProjectId: Long? = null,
    val gtdNextAction: Boolean = false,
    val gtdSomedayMaybe: Boolean = false,
    val gtdWaitingFor: String? = null
) {
    val isCompleted: Boolean
        get() = status == TaskStatus.COMPLETED

    val isActive: Boolean
        get() = status == TaskStatus.IN_PROGRESS

    val isOverdue: Boolean
        get() = dueDate != null && dueDate < System.currentTimeMillis() && !isCompleted

    val hasReminder: Boolean
        get() = triggerDateTime != null

    val isTimeTracked: Boolean
        get() = type == TaskType.PERFORMED || type == TaskType.COMBINED

    fun canStartTracking(): Boolean {
        return isTimeTracked && (status == TaskStatus.PENDING || status == TaskStatus.PAUSED || status == TaskStatus.TODO)
    }

    fun canPauseTracking(): Boolean {
        return isTimeTracked && status == TaskStatus.IN_PROGRESS
    }
}
