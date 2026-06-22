package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    // ============ Observe ============

    fun observeAllTasks(): Flow<List<Task>>

    fun observeActiveTasks(): Flow<List<Task>>

    fun observeCompletedTasks(): Flow<List<Task>>

    fun observeTasksByCategory(categoryId: Long): Flow<List<Task>>

    fun observeTasksByType(taskType: TaskType): Flow<List<Task>>

    fun observeTasksByStatus(status: TaskStatus): Flow<List<Task>>

    fun observeTaskById(taskId: Long): Flow<Task?>

    fun observeTasksDueToday(): Flow<List<Task>>

    fun observeOverdueTasks(): Flow<List<Task>>

    fun observePendingReminders(): Flow<List<Task>>

    fun observeActiveTask(): Flow<Task?>

    // ============ GTD Observe ============

    fun observeNextActions(): Flow<List<Task>>

    fun observeSomedayMaybe(): Flow<List<Task>>

    fun observeWaitingFor(): Flow<List<Task>>

    fun observeTasksByContext(context: String): Flow<List<Task>>

    fun observeTasksByProject(projectId: Long): Flow<List<Task>>

    fun observeInboxTasks(): Flow<List<Task>>

    // ============ CRUD ============

    suspend fun getTaskById(taskId: Long): Task?

    suspend fun createTask(task: Task): Long

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(taskId: Long)

    suspend fun completeTask(taskId: Long)

    // ============ Time Tracking ============

    suspend fun updateTimeTracking(taskId: Long, timeSpentMs: Long, lastResumedAt: Long?)

    suspend fun updateTaskStatus(taskId: Long, status: TaskStatus, isPaused: Boolean)

    suspend fun getActiveTask(): Task?

    // ============ Reminders ============

    suspend fun updateTriggerTime(taskId: Long, newTriggerTime: Long)

    suspend fun getTriggeredReminders(): List<Task>

    // ============ Statistics ============

    suspend fun getActiveTaskCount(): Int

    suspend fun getCompletedTaskCount(): Int

    suspend fun getOverdueCount(): Int

    suspend fun getTotalTimeSpentToday(): Long
}
