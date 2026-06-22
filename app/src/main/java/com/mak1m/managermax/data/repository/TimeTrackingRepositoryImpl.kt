package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.TimeSessionDao
import com.mak1m.managermax.data.local.entity.TimeSessionEntity
import com.mak1m.managermax.data.mapper.TimeSessionMapper
import com.mak1m.managermax.domain.model.TimeSession
import com.mak1m.managermax.domain.repository.TimeTrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class TimeTrackingRepositoryImpl @Inject constructor(
    private val timeSessionDao: TimeSessionDao,
    private val timeSessionMapper: TimeSessionMapper
) : TimeTrackingRepository {

    override fun observeSessionsForTask(taskId: Long): Flow<List<TimeSession>> {
        return timeSessionDao.observeSessionsByTask(taskId).map { timeSessionMapper.toDomainList(it) }
    }

    override fun observeActiveSession(): Flow<TimeSession?> {
        return timeSessionDao.observeActiveSession().map { it?.let { timeSessionMapper.toDomain(it) } }
    }

    override fun observeSessionsToday(): Flow<List<TimeSession>> {
        val (startOfDay, endOfDay) = getTodayBounds()
        return timeSessionDao.observeSessionsBetween(startOfDay, endOfDay)
            .map { timeSessionMapper.toDomainList(it) }
    }

    override suspend fun createSession(session: TimeSession): Long {
        val entity = timeSessionMapper.toEntity(session)
        return timeSessionDao.insertSession(entity)
    }

    override suspend fun startSession(taskId: Long, isPomodoro: Boolean, pomodoroType: String?): Long {
        val session = TimeSessionEntity(
            taskId = taskId,
            startTime = System.currentTimeMillis(),
            isPomodoro = isPomodoro,
            pomodoroType = pomodoroType
        )
        return timeSessionDao.insertSession(session)
    }

    override suspend fun endSession(sessionId: Long) {
        val session = timeSessionDao.getSessionById(sessionId) ?: return
        val endTime = System.currentTimeMillis()
        val durationMs = endTime - session.startTime
        timeSessionDao.endSession(sessionId, endTime, durationMs)
    }

    override suspend fun getActiveSession(taskId: Long): TimeSession? {
        return timeSessionDao.getActiveSession(taskId)?.let { timeSessionMapper.toDomain(it) }
    }

    override suspend fun getAnyActiveSession(): TimeSession? {
        return timeSessionDao.getAnyActiveSession()?.let { timeSessionMapper.toDomain(it) }
    }

    override suspend fun getTotalTimeForTask(taskId: Long): Long {
        return timeSessionDao.getTotalTimeForTask(taskId) ?: 0L
    }

    override suspend fun getTotalTimeToday(): Long {
        val (startOfDay, endOfDay) = getTodayBounds()
        return timeSessionDao.getTotalTimeBetween(startOfDay, endOfDay) ?: 0L
    }

    override suspend fun getSessionsByTask(taskId: Long): List<TimeSession> {
        return timeSessionMapper.toDomainList(timeSessionDao.getSessionsByTask(taskId))
    }

    override suspend fun getPomodoroWorkSessionCount(taskId: Long): Int {
        return timeSessionDao.getPomodoroWorkSessionCount(taskId)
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
