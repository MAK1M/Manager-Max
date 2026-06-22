package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.NotificationScheduleEntity
import com.mak1m.managermax.domain.model.NotificationSchedule
import com.mak1m.managermax.domain.model.NotificationType
import javax.inject.Inject

class NotificationScheduleMapper @Inject constructor() {

    fun toDomain(entity: NotificationScheduleEntity): NotificationSchedule {
        return NotificationSchedule(
            id = entity.id,
            taskId = entity.taskId,
            scheduledTime = entity.scheduledTime,
            type = NotificationType.valueOf(entity.type),
            isDelivered = entity.isDelivered,
            isSnoozed = entity.isSnoozed,
            snoozeUntil = entity.snoozeUntil,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: NotificationSchedule): NotificationScheduleEntity {
        return NotificationScheduleEntity(
            id = domain.id,
            taskId = domain.taskId,
            scheduledTime = domain.scheduledTime,
            type = domain.type.name,
            isDelivered = domain.isDelivered,
            isSnoozed = domain.isSnoozed,
            snoozeUntil = domain.snoozeUntil,
            createdAt = domain.createdAt
        )
    }

    fun toDomainList(entities: List<NotificationScheduleEntity>): List<NotificationSchedule> {
        return entities.map { toDomain(it) }
    }
}
