package com.mak1m.managermax.domain.usecase.task

import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.repository.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(task: Task) {
        taskRepository.updateTask(task)
    }
}
