package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.PomodoroSessionEntity
import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.model.PomodoroState
import javax.inject.Inject

class PomodoroSessionMapper @Inject constructor() {

    fun toDomain(entity: PomodoroSessionEntity): PomodoroSession {
        return PomodoroSession(
            id = entity.id,
            taskId = entity.taskId,
            startTime = entity.startTime,
            endTime = entity.endTime,
            duration = entity.duration,
            workDurationMs = entity.workDurationMs,
            shortBreakDurationMs = entity.shortBreakDurationMs,
            longBreakDurationMs = entity.longBreakDurationMs,
            completedCycles = entity.completedCycles,
            completedPomodoros = entity.completedPomodoros,
            totalCycles = entity.totalCycles,
            state = PomodoroState.valueOf(entity.state),
            currentPhaseRemainingMs = entity.currentPhaseRemainingMs,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: PomodoroSession): PomodoroSessionEntity {
        return PomodoroSessionEntity(
            id = domain.id,
            taskId = domain.taskId,
            startTime = domain.startTime,
            endTime = domain.endTime,
            duration = domain.duration,
            workDurationMs = domain.workDurationMs,
            shortBreakDurationMs = domain.shortBreakDurationMs,
            longBreakDurationMs = domain.longBreakDurationMs,
            completedCycles = domain.completedCycles,
            completedPomodoros = domain.completedPomodoros,
            totalCycles = domain.totalCycles,
            state = domain.state.name,
            currentPhaseRemainingMs = domain.currentPhaseRemainingMs,
            createdAt = domain.createdAt
        )
    }

    fun toDomainList(entities: List<PomodoroSessionEntity>): List<PomodoroSession> {
        return entities.map { toDomain(it) }
    }
}
