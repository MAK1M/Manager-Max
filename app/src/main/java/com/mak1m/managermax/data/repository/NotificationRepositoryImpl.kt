package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.NotificationScheduleDao
import com.mak1m.managermax.data.mapper.NotificationScheduleMapper
import com.mak1m.managermax.domain.model.NotificationSchedule
import com.mak1m.managermax.domain.model.NotificationType
import com.mak1m.managermax.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationScheduleDao: NotificationScheduleDao,
    private val notificationScheduleMapper: NotificationScheduleMapper
) : NotificationRepository {

    override fun observeSchedulesForTask(taskId: Long): Flow<List<NotificationSchedule>> {
        return notificationScheduleDao.observeSchedulesForTask(taskId)
            .map { notificationScheduleMapper.toDomainList(it) }
    }

    override fun observeUpcomingNotifications(): Flow<List<NotificationSchedule>> {
        return notificationScheduleDao.observeUpcomingNotifications(System.currentTimeMillis())
            .map { notificationScheduleMapper.toDomainList(it) }
    }

    override fun observeSchedulesByType(type: NotificationType): Flow<List<NotificationSchedule>> {
        return notificationScheduleDao.observeSchedulesByType(type.name)
            .map { notificationScheduleMapper.toDomainList(it) }
    }

    override suspend fun createSchedule(schedule: NotificationSchedule): Long {
        val entity = notificationScheduleMapper.toEntity(schedule)
        return notificationScheduleDao.insertSchedule(entity)
    }

    override suspend fun updateSchedule(schedule: NotificationSchedule) {
        val entity = notificationScheduleMapper.toEntity(schedule)
        notificationScheduleDao.updateSchedule(entity)
    }

    override suspend fun deleteSchedule(scheduleId: Long) {
        notificationScheduleDao.deleteScheduleById(scheduleId)
    }

    override suspend fun deleteSchedulesForTask(taskId: Long) {
        notificationScheduleDao.deleteSchedulesForTask(taskId)
    }

    override suspend fun getScheduleById(scheduleId: Long): NotificationSchedule? {
        return notificationScheduleDao.getScheduleById(scheduleId)?.let {
            notificationScheduleMapper.toDomain(it)
        }
    }

    override suspend fun getSchedulesForTask(taskId: Long): List<NotificationSchedule> {
        return notificationScheduleMapper.toDomainList(
            notificationScheduleDao.getSchedulesForTask(taskId)
        )
    }

    override suspend fun getPendingNotifications(): List<NotificationSchedule> {
        return notificationScheduleMapper.toDomainList(
            notificationScheduleDao.getPendingNotifications(System.currentTimeMillis())
        )
    }

    override suspend fun getAllPendingSchedules(): List<NotificationSchedule> {
        return notificationScheduleMapper.toDomainList(
            notificationScheduleDao.getAllPendingSchedules()
        )
    }

    override suspend fun markAsDelivered(scheduleId: Long) {
        notificationScheduleDao.markAsDelivered(scheduleId)
    }

    override suspend fun snoozeNotification(scheduleId: Long, snoozeUntil: Long) {
        notificationScheduleDao.snoozeNotification(scheduleId, snoozeUntil)
    }
}
