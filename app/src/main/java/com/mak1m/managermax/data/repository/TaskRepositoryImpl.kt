package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.TaskDao
import com.mak1m.managermax.data.mapper.TaskMapper
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val taskMapper: TaskMapper
) : TaskRepository {

    // ============ Observe ============

    override fun observeAllTasks(): Flow<List<Task>> {
        return taskDao.observeAllTasks().map { taskMapper.toDomainList(it) }
    }

    override fun observeActiveTasks(): Flow<List<Task>> {
        return taskDao.observeActiveTasks().map { taskMapper.toDomainList(it) }
    }

    override fun observeCompletedTasks(): Flow<List<Task>> {
        return taskDao.observeCompletedTasks().map { taskMapper.toDomainList(it) }
    }

    override fun observeTasksByCategory(categoryId: Long): Flow<List<Task>> {
        return taskDao.observeTasksByCategory(categoryId).map { taskMapper.toDomainList(it) }
    }

    override fun observeTasksByType(taskType: TaskType): Flow<List<Task>> {
        return taskDao.observeTasksByType(taskType.name).map { taskMapper.toDomainList(it) }
    }

    override fun observeTasksByStatus(status: TaskStatus): Flow<List<Task>> {
        return taskDao.observeTasksByStatus(status.name).map { taskMapper.toDomainList(it) }
    }

    override fun observeTaskById(taskId: Long): Flow<Task?> {
        return taskDao.observeTaskById(taskId).map { it?.let { taskMapper.toDomain(it) } }
    }

    override fun observeTasksDueToday(): Flow<List<Task>> {
        val (startOfDay, endOfDay) = getTodayBounds()
        return taskDao.observeTasksDueToday(startOfDay, endOfDay).map { taskMapper.toDomainList(it) }
    }

    override fun observeOverdueTasks(): Flow<List<Task>> {
        return taskDao.observeOverdueTasks(System.currentTimeMillis()).map { taskMapper.toDomainList(it) }
    }

    override fun observePendingReminders(): Flow<List<Task>> {
        return taskDao.observePendingReminders(System.currentTimeMillis()).map { taskMapper.toDomainList(it) }
    }

    override fun observeActiveTask(): Flow<Task?> {
        return taskDao.observeActiveTask().map { it?.let { taskMapper.toDomain(it) } }
    }

    // ============ GTD Observe ============

    override fun observeNextActions(): Flow<List<Task>> {
        return taskDao.observeNextActions().map { taskMapper.toDomainList(it) }
    }

    override fun observeSomedayMaybe(): Flow<List<Task>> {
        return taskDao.observeSomedayMaybe().map { taskMapper.toDomainList(it) }
    }

    override fun observeWaitingFor(): Flow<List<Task>> {
        return taskDao.observeWaitingFor().map { taskMapper.toDomainList(it) }
    }

    override fun observeTasksByContext(context: String): Flow<List<Task>> {
        return taskDao.observeTasksByContext(context).map { taskMapper.toDomainList(it) }
    }

    override fun observeTasksByProject(projectId: Long): Flow<List<Task>> {
        return taskDao.observeTasksByProject(projectId).map { taskMapper.toDomainList(it) }
    }

    override fun observeInboxTasks(): Flow<List<Task>> {
        return taskDao.observeInboxTasks().map { taskMapper.toDomainList(it) }
    }

    // ============ CRUD ============

    override suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)?.let { taskMapper.toDomain(it) }
    }

    override suspend fun createTask(task: Task): Long {
        val entity = taskMapper.toEntity(task)
        return taskDao.insertTask(entity)
    }

    override suspend fun updateTask(task: Task) {
        val entity = taskMapper.toEntity(task)
        taskDao.updateTask(entity)
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
    }

    override suspend fun completeTask(taskId: Long) {
        taskDao.completeTask(taskId)
    }

    // ============ Time Tracking ============

    override suspend fun updateTimeTracking(taskId: Long, timeSpentMs: Long, lastResumedAt: Long?) {
        taskDao.updateTimeTracking(taskId, timeSpentMs, lastResumedAt)
    }

    override suspend fun updateTaskStatus(taskId: Long, status: TaskStatus, isPaused: Boolean) {
        taskDao.updateTaskStatus(taskId, status.name, isPaused)
    }

    override suspend fun getActiveTask(): Task? {
        return taskDao.getActiveTask()?.let { taskMapper.toDomain(it) }
    }

    // ============ Reminders ============

    override suspend fun updateTriggerTime(taskId: Long, newTriggerTime: Long) {
        taskDao.updateTriggerTime(taskId, newTriggerTime)
    }

    override suspend fun getTriggeredReminders(): List<Task> {
        return taskMapper.toDomainList(taskDao.getTriggeredReminders(System.currentTimeMillis()))
    }

    // ============ Statistics ============

    override suspend fun getActiveTaskCount(): Int {
        return taskDao.getActiveTaskCount()
    }

    override suspend fun getCompletedTaskCount(): Int {
        return taskDao.getCompletedTaskCount()
    }

    override suspend fun getOverdueCount(): Int {
        return taskDao.getOverdueCount(System.currentTimeMillis())
    }

    override suspend fun getTotalTimeSpentToday(): Long {
        val (startOfDay, endOfDay) = getTodayBounds()
        return taskDao.getTotalTimeSpentBetween(startOfDay, endOfDay) ?: 0L
    }

    private fun getTodayBounds(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis - 1

        return Pair(startOfDay, endOfDay)
    }
}
