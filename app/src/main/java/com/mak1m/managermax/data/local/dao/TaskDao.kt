package com.mak1m.managermax.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mak1m.managermax.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    // ============ Basic CRUD ============

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun observeTaskById(taskId: Long): Flow<TaskEntity?>

    // ============ List Queries ============

    @Query("SELECT * FROM tasks ORDER BY priority DESC, dueDate ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status != 'COMPLETED' ORDER BY priority DESC, dueDate ASC, createdAt DESC")
    fun observeActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status = 'COMPLETED' ORDER BY completedAt DESC")
    fun observeCompletedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId AND status != 'COMPLETED' ORDER BY priority DESC, dueDate ASC")
    fun observeTasksByCategory(categoryId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE type = :type AND status != 'COMPLETED' ORDER BY priority DESC, dueDate ASC")
    fun observeTasksByType(type: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY priority DESC, dueDate ASC")
    fun observeTasksByStatus(status: String): Flow<List<TaskEntity>>

    // ============ Due Date Queries ============

    @Query("""
        SELECT * FROM tasks
        WHERE dueDate BETWEEN :startOfDay AND :endOfDay
        ORDER BY
            CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END,
            priority DESC,
            dueDate ASC
    """)
    fun observeTasksDueToday(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dueDate < :now AND status != 'COMPLETED' ORDER BY dueDate ASC")
    fun observeOverdueTasks(now: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE dueDate IS NOT NULL AND status != 'COMPLETED' ORDER BY dueDate ASC")
    fun observeTasksWithDueDate(): Flow<List<TaskEntity>>

    // ============ Reminder Queries ============

    @Query("""
        SELECT * FROM tasks
        WHERE triggerDateTime IS NOT NULL
        AND triggerDateTime > :now
        AND status = 'PENDING'
        ORDER BY triggerDateTime ASC
    """)
    fun observePendingReminders(now: Long): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks
        WHERE triggerDateTime IS NOT NULL
        AND triggerDateTime <= :now
        AND status = 'PENDING'
    """)
    suspend fun getTriggeredReminders(now: Long): List<TaskEntity>

    // ============ GTD Queries ============

    @Query("SELECT * FROM tasks WHERE gtdNextAction = 1 AND status != 'COMPLETED' ORDER BY priority DESC")
    fun observeNextActions(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE gtdSomedayMaybe = 1 AND status != 'COMPLETED' ORDER BY createdAt DESC")
    fun observeSomedayMaybe(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE gtdWaitingFor IS NOT NULL AND status != 'COMPLETED' ORDER BY createdAt DESC")
    fun observeWaitingFor(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE gtdContext = :context AND status != 'COMPLETED' ORDER BY priority DESC")
    fun observeTasksByContext(context: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE gtdProjectId = :projectId ORDER BY priority DESC, createdAt ASC")
    fun observeTasksByProject(projectId: Long): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks
        WHERE gtdNextAction = 0
        AND gtdSomedayMaybe = 0
        AND gtdProjectId IS NULL
        AND gtdWaitingFor IS NULL
        AND status != 'COMPLETED'
        ORDER BY createdAt DESC
    """)
    fun observeInboxTasks(): Flow<List<TaskEntity>>

    // ============ Time Tracking Updates ============

    @Query("""
        UPDATE tasks
        SET timeSpentMs = :timeSpentMs, lastResumedAt = :lastResumedAt
        WHERE id = :taskId
    """)
    suspend fun updateTimeTracking(taskId: Long, timeSpentMs: Long, lastResumedAt: Long?)

    @Query("UPDATE tasks SET status = :status, isPaused = :isPaused WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Long, status: String, isPaused: Boolean)

    @Query("UPDATE tasks SET status = 'COMPLETED', completedAt = :completedAt WHERE id = :taskId")
    suspend fun completeTask(taskId: Long, completedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET triggerDateTime = :newTriggerTime WHERE id = :taskId")
    suspend fun updateTriggerTime(taskId: Long, newTriggerTime: Long)

    // ============ Statistics Queries ============

    @Query("SELECT COUNT(*) FROM tasks WHERE status != 'COMPLETED'")
    suspend fun getActiveTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED'")
    suspend fun getCompletedTaskCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate < :now AND status != 'COMPLETED'")
    suspend fun getOverdueCount(now: Long): Int

    @Query("SELECT SUM(timeSpentMs) FROM tasks WHERE completedAt BETWEEN :startTime AND :endTime")
    suspend fun getTotalTimeSpentBetween(startTime: Long, endTime: Long): Long?

    @Query("SELECT * FROM tasks WHERE status = 'IN_PROGRESS' LIMIT 1")
    suspend fun getActiveTask(): TaskEntity?

    @Query("SELECT * FROM tasks WHERE status = 'IN_PROGRESS' LIMIT 1")
    fun observeActiveTask(): Flow<TaskEntity?>
}