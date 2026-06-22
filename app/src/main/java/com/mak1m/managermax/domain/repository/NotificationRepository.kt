package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.NotificationSchedule
import com.mak1m.managermax.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    fun observeSchedulesForTask(taskId: Long): Flow<List<NotificationSchedule>>

    fun observeUpcomingNotifications(): Flow<List<NotificationSchedule>>

    fun observeSchedulesByType(type: NotificationType): Flow<List<NotificationSchedule>>

    suspend fun createSchedule(schedule: NotificationSchedule): Long

    suspend fun updateSchedule(schedule: NotificationSchedule)

    suspend fun deleteSchedule(scheduleId: Long)

    suspend fun deleteSchedulesForTask(taskId: Long)

    suspend fun getScheduleById(scheduleId: Long): NotificationSchedule?

    suspend fun getSchedulesForTask(taskId: Long): List<NotificationSchedule>

    suspend fun getPendingNotifications(): List<NotificationSchedule>

    suspend fun getAllPendingSchedules(): List<NotificationSchedule>

    suspend fun markAsDelivered(scheduleId: Long)

    suspend fun snoozeNotification(scheduleId: Long, snoozeUntil: Long)
}
