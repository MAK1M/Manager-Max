package com.mak1m.managermax.domain.usecase.task

import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksByCategoryUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(categoryId: Long): Flow<List<Task>> {
        return taskRepository.observeTasksByCategory(categoryId)
    }
}
