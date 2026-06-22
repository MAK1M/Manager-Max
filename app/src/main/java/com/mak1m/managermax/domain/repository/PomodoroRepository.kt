package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.model.PomodoroState
import kotlinx.coroutines.flow.Flow

interface PomodoroRepository {

    fun observeActiveSession(): Flow<PomodoroSession?>

    fun observeLatestSessionForTask(taskId: Long): Flow<PomodoroSession?>

    fun observeTodaySessions(): Flow<List<PomodoroSession>>

    suspend fun createSession(session: PomodoroSession): Long

    suspend fun updateSession(session: PomodoroSession)

    suspend fun getActiveSession(): PomodoroSession?

    suspend fun getSessionById(sessionId: Long): PomodoroSession?

    suspend fun updateSessionState(
        sessionId: Long,
        state: PomodoroState,
        remainingMs: Long,
        completedCycles: Int
    )

    suspend fun resetSession(sessionId: Long)

    suspend fun getTotalCyclesToday(): Int
}
