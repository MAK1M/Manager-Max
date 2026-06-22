package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.PomodoroSessionDao
import com.mak1m.managermax.data.mapper.PomodoroSessionMapper
import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.model.PomodoroState
import com.mak1m.managermax.domain.repository.PomodoroRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class PomodoroRepositoryImpl @Inject constructor(
    private val pomodoroSessionDao: PomodoroSessionDao,
    private val pomodoroSessionMapper: PomodoroSessionMapper
) : PomodoroRepository {

    override fun observeActiveSession(): Flow<PomodoroSession?> {
        return pomodoroSessionDao.observeActiveSession().map {
            it?.let { pomodoroSessionMapper.toDomain(it) }
        }
    }

    override fun observeLatestSessionForTask(taskId: Long): Flow<PomodoroSession?> {
        return pomodoroSessionDao.observeLatestSessionForTask(taskId).map {
            it?.let { pomodoroSessionMapper.toDomain(it) }
        }
    }

    override fun observeTodaySessions(): Flow<List<PomodoroSession>> {
        val (startOfDay, endOfDay) = getTodayBounds()
        return pomodoroSessionDao.observeSessionsBetween(startOfDay, endOfDay).map {
            pomodoroSessionMapper.toDomainList(it)
        }
    }

    override suspend fun createSession(session: PomodoroSession): Long {
        val entity = pomodoroSessionMapper.toEntity(session)
        return pomodoroSessionDao.insertOrUpdate(entity)
    }

    override suspend fun updateSession(session: PomodoroSession) {
        val entity = pomodoroSessionMapper.toEntity(session)
        pomodoroSessionDao.updateSession(entity)
    }

    override suspend fun getActiveSession(): PomodoroSession? {
        return pomodoroSessionDao.getActiveSession()?.let { pomodoroSessionMapper.toDomain(it) }
    }

    override suspend fun getSessionById(sessionId: Long): PomodoroSession? {
        return pomodoroSessionDao.getSessionById(sessionId)?.let { pomodoroSessionMapper.toDomain(it) }
    }

    override suspend fun updateSessionState(
        sessionId: Long,
        state: PomodoroState,
        remainingMs: Long,
        completedCycles: Int
    ) {
        pomodoroSessionDao.updateSessionState(sessionId, state.name, remainingMs, completedCycles)
    }

    override suspend fun resetSession(sessionId: Long) {
        pomodoroSessionDao.resetSession(sessionId)
    }

    override suspend fun getTotalCyclesToday(): Int {
        val (startOfDay, endOfDay) = getTodayBounds()
        return pomodoroSessionDao.getTotalCyclesBetween(startOfDay, endOfDay) ?: 0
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
