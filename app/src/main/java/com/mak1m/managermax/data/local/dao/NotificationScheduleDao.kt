package com.mak1m.managermax.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mak1m.managermax.data.local.entity.NotificationScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationScheduleDao {
    @Insert
    suspend fun insertSchedule(schedule: NotificationScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: NotificationScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: NotificationScheduleEntity)

    @Query("DELETE FROM notification_schedules WHERE id = :scheduleId")
    suspend fun deleteScheduleById(scheduleId: Long)

    @Query("SELECT * FROM notification_schedules WHERE id = :scheduleId")
    suspend fun getScheduleById(scheduleId: Long): NotificationScheduleEntity?

    @Query("SELECT * FROM notification_schedules WHERE taskId = :taskId")
    fun observeSchedulesForTask(taskId: Long): Flow<List<NotificationScheduleEntity>>

    @Query("SELECT * FROM notification_schedules WHERE taskId = :taskId")
    suspend fun getSchedulesForTask(taskId: Long): List<NotificationScheduleEntity>

    @Query("DELETE FROM notification_schedules WHERE taskId = :taskId")
    suspend fun deleteSchedulesForTask(taskId: Long)

    @Query("""
        SELECT * FROM notification_schedules
        WHERE scheduledTime <= :now AND isDelivered = 0
        ORDER BY scheduledTime ASC
    """)
    suspend fun getPendingNotifications(now: Long): List<NotificationScheduleEntity>

    @Query("""
        SELECT * FROM notification_schedules
        WHERE scheduledTime > :now AND isDelivered = 0
        ORDER BY scheduledTime ASC
    """)
    fun observeUpcomingNotifications(now: Long): Flow<List<NotificationScheduleEntity>>

    @Query("UPDATE notification_schedules SET isDelivered = 1 WHERE id = :scheduleId")
    suspend fun markAsDelivered(scheduleId: Long)

    @Query("""
        UPDATE notification_schedules
        SET isSnoozed = 1, snoozeUntil = :snoozeUntil, scheduledTime = :snoozeUntil
        WHERE id = :scheduleId
    """)
    suspend fun snoozeNotification(scheduleId: Long, snoozeUntil: Long)

    @Query("SELECT * FROM notification_schedules WHERE isDelivered = 0 ORDER BY scheduledTime ASC")
    suspend fun getAllPendingSchedules(): List<NotificationScheduleEntity>

    @Query("SELECT * FROM notification_schedules WHERE type = :type AND isDelivered = 0")
    fun observeSchedulesByType(type: String): Flow<List<NotificationScheduleEntity>>
}