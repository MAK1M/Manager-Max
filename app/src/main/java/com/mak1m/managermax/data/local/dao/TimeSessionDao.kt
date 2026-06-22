package com.mak1m.managermax.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mak1m.managermax.data.local.entity.TimeSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimeSessionDao {
    @Insert
    suspend fun insertSession(session: TimeSessionEntity): Long

    @Update
    suspend fun updateSession(session: TimeSessionEntity)

    @Delete
    suspend fun deleteSession(session: TimeSessionEntity)

    @Query("SELECT * FROM time_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): TimeSessionEntity?

    @Query("SELECT * FROM time_sessions WHERE taskId = :taskId ORDER BY startTime DESC")
    fun observeSessionsByTask(taskId: Long): Flow<List<TimeSessionEntity>>

    @Query("SELECT * FROM time_sessions WHERE taskId = :taskId ORDER BY startTime DESC")
    suspend fun getSessionsByTask(taskId: Long): List<TimeSessionEntity>

    @Query("SELECT SUM(durationMs) FROM time_sessions WHERE taskId = :taskId")
    suspend fun getTotalTimeForTask(taskId: Long): Long?

    @Query("SELECT * FROM time_sessions WHERE endTime IS NULL AND taskId = :taskId LIMIT 1")
    suspend fun getActiveSession(taskId: Long): TimeSessionEntity?

    @Query("SELECT * FROM time_sessions WHERE endTime IS NULL LIMIT 1")
    suspend fun getAnyActiveSession(): TimeSessionEntity?

    @Query("SELECT * FROM time_sessions WHERE endTime IS NULL LIMIT 1")
    fun observeActiveSession(): Flow<TimeSessionEntity?>

    @Query("""
        UPDATE time_sessions
        SET endTime = :endTime, durationMs = :durationMs
        WHERE id = :sessionId
    """)
    suspend fun endSession(sessionId: Long, endTime: Long, durationMs: Long)

    @Query("""
        SELECT * FROM time_sessions
        WHERE startTime BETWEEN :startTime AND :endTime
        ORDER BY startTime DESC
    """)
    fun observeSessionsBetween(startTime: Long, endTime: Long): Flow<List<TimeSessionEntity>>

    @Query("""
        SELECT SUM(durationMs) FROM time_sessions
        WHERE startTime BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalTimeBetween(startTime: Long, endTime: Long): Long?

    @Query("""
        SELECT * FROM time_sessions
        WHERE isPomodoro = 1 AND taskId = :taskId
        ORDER BY startTime DESC
    """)
    fun observePomodoroSessionsByTask(taskId: Long): Flow<List<TimeSessionEntity>>

    @Query("SELECT COUNT(*) FROM time_sessions WHERE isPomodoro = 1 AND pomodoroType = 'WORK' AND taskId = :taskId")
    suspend fun getPomodoroWorkSessionCount(taskId: Long): Int
}