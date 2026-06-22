package com.mak1m.managermax.domain.usecase.pomodoro

import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.repository.PomodoroRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTodayPomodoroSessionsUseCase @Inject constructor(
    private val pomodoroRepository: PomodoroRepository
) {
    operator fun invoke(): Flow<List<PomodoroSession>> {
        return pomodoroRepository.observeTodaySessions()
    }
}
