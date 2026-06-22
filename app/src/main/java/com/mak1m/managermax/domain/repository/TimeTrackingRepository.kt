package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.TimeSession
import kotlinx.coroutines.flow.Flow

interface TimeTrackingRepository {

    fun observeSessionsForTask(taskId: Long): Flow<List<TimeSession>>

    fun observeActiveSession(): Flow<TimeSession?>

    fun observeSessionsToday(): Flow<List<TimeSession>>

    suspend fun createSession(session: TimeSession): Long

    suspend fun startSession(taskId: Long, isPomodoro: Boolean = false, pomodoroType: String? = null): Long

    suspend fun endSession(sessionId: Long)

    suspend fun getActiveSession(taskId: Long): TimeSession?

    suspend fun getAnyActiveSession(): TimeSession?

    suspend fun getTotalTimeForTask(taskId: Long): Long

    suspend fun getTotalTimeToday(): Long

    suspend fun getSessionsByTask(taskId: Long): List<TimeSession>

    suspend fun getPomodoroWorkSessionCount(taskId: Long): Int
}
