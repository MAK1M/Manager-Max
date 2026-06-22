package com.mak1m.managermax.domain.model

data class NotificationSchedule(
    val id: Long = 0,
    val taskId: Long,
    val scheduledTime: Long,
    val type: NotificationType,
    val isDelivered: Boolean = false,
    val isSnoozed: Boolean = false,
    val snoozeUntil: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class NotificationType {
    REMINDER,
    DUE_DATE,
    POMODORO_END,
    CUSTOM
}
