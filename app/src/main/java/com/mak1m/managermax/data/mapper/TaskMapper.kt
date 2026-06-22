package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.TaskEntity
import com.mak1m.managermax.domain.model.Priority
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import javax.inject.Inject

class TaskMapper @Inject constructor() {

    fun toDomain(entity: TaskEntity): Task {
        return Task(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            categoryId = entity.categoryId,
            priority = Priority.fromValue(entity.priority),
            dueDate = entity.dueDate,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            completedAt = entity.completedAt,
            type = TaskType.valueOf(entity.type),
            status = TaskStatus.valueOf(entity.status),
            triggerDateTime = entity.triggerDateTime,
            timeSpentMs = entity.timeSpentMs,
            isPaused = entity.isPaused,
            lastResumedAt = entity.lastResumedAt,
            estimatedPomodoros = entity.estimatedPomodoros,
            completedPomodoros = entity.completedPomodoros,
            isRecurring = entity.isRecurring,
            recurringPattern = entity.recurringPattern,
            gtdContext = entity.gtdContext,
            gtdProjectId = entity.gtdProjectId,
            gtdNextAction = entity.gtdNextAction,
            gtdSomedayMaybe = entity.gtdSomedayMaybe,
            gtdWaitingFor = entity.gtdWaitingFor
        )
    }

    fun toEntity(domain: Task): TaskEntity {
        return TaskEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            categoryId = domain.categoryId,
            priority = domain.priority.value,
            dueDate = domain.dueDate,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            completedAt = domain.completedAt,
            type = domain.type.name,
            status = domain.status.name,
            triggerDateTime = domain.triggerDateTime,
            timeSpentMs = domain.timeSpentMs,
            isPaused = domain.isPaused,
            lastResumedAt = domain.lastResumedAt,
            estimatedPomodoros = domain.estimatedPomodoros,
            completedPomodoros = domain.completedPomodoros,
            isRecurring = domain.isRecurring,
            recurringPattern = domain.recurringPattern,
            gtdContext = domain.gtdContext,
            gtdProjectId = domain.gtdProjectId,
            gtdNextAction = domain.gtdNextAction,
            gtdSomedayMaybe = domain.gtdSomedayMaybe,
            gtdWaitingFor = domain.gtdWaitingFor
        )
    }

    fun toDomainList(entities: List<TaskEntity>): List<Task> {
        return entities.map { toDomain(it) }
    }
}
