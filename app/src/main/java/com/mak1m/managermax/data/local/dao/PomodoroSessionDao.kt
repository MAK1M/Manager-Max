package com.mak1m.managermax.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mak1m.managermax.data.local.entity.PomodoroSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(session: PomodoroSessionEntity): Long

    @Update
    suspend fun updateSession(session: PomodoroSessionEntity)

    @Delete
    suspend fun deleteSession(session: PomodoroSessionEntity)

    @Query("SELECT * FROM pomodoro_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): PomodoroSessionEntity?

    @Query("SELECT * FROM pomodoro_sessions WHERE taskId = :taskId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestSessionForTask(taskId: Long): PomodoroSessionEntity?

    @Query("SELECT * FROM pomodoro_sessions WHERE taskId = :taskId ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestSessionForTask(taskId: Long): Flow<PomodoroSessionEntity?>

    @Query("SELECT * FROM pomodoro_sessions WHERE state != 'IDLE' ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveSession(): PomodoroSessionEntity?

    @Query("SELECT * FROM pomodoro_sessions WHERE state != 'IDLE' ORDER BY createdAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<PomodoroSessionEntity?>

    @Query("""
        UPDATE pomodoro_sessions
        SET state = :state, currentPhaseRemainingMs = :remainingMs, completedCycles = :cycles
        WHERE id = :sessionId
    """)
    suspend fun updateSessionState(sessionId: Long, state: String, remainingMs: Long, cycles: Int)

    @Query("UPDATE pomodoro_sessions SET state = 'IDLE' WHERE id = :sessionId")
    suspend fun resetSession(sessionId: Long)

    @Query("SELECT * FROM pomodoro_sessions ORDER BY createdAt DESC")
    fun observeAllSessions(): Flow<List<PomodoroSessionEntity>>

    @Query("SELECT * FROM pomodoro_sessions WHERE createdAt BETWEEN :startTime AND :endTime ORDER BY createdAt DESC")
    fun observeSessionsBetween(startTime: Long, endTime: Long): Flow<List<PomodoroSessionEntity>>

    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE state = 'WORKING'")
    suspend fun getActiveWorkingCount(): Int

    @Query("""
        SELECT SUM(completedCycles) FROM pomodoro_sessions
        WHERE createdAt BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalCyclesBetween(startTime: Long, endTime: Long): Int?
}