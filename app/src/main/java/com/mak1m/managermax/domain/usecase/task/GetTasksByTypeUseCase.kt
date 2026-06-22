package com.mak1m.managermax.domain.usecase.task

import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksByTypeUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(type: TaskType): Flow<List<Task>> {
        return taskRepository.observeTasksByType(type)
    }
}
