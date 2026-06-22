package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.TimeSessionEntity
import com.mak1m.managermax.domain.model.PomodoroPhase
import com.mak1m.managermax.domain.model.TimeSession
import javax.inject.Inject

class TimeSessionMapper @Inject constructor() {

    fun toDomain(entity: TimeSessionEntity): TimeSession {
        return TimeSession(
            id = entity.id,
            taskId = entity.taskId,
            startTime = entity.startTime,
            endTime = entity.endTime,
            duration = entity.durationMs,
            notes = entity.notes,
            isPomodoro = entity.isPomodoro,
            pomodoroType = entity.pomodoroType?.let { PomodoroPhase.valueOf(it) }
        )
    }

    fun toEntity(domain: TimeSession): TimeSessionEntity {
        return TimeSessionEntity(
            id = domain.id,
            taskId = domain.taskId,
            startTime = domain.startTime,
            endTime = domain.endTime,
            durationMs = domain.duration,
            notes = domain.notes,
            isPomodoro = domain.isPomodoro,
            pomodoroType = domain.pomodoroType?.name
        )
    }

    fun toDomainList(entities: List<TimeSessionEntity>): List<TimeSession> {
        return entities.map { toDomain(it) }
    }
}
