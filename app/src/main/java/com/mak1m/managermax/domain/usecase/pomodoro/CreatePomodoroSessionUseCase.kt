package com.mak1m.managermax.domain.usecase.pomodoro

import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.repository.PomodoroRepository
import javax.inject.Inject

class CreatePomodoroSessionUseCase @Inject constructor(
    private val pomodoroRepository: PomodoroRepository
) {
    suspend operator fun invoke(session: PomodoroSession): Long {
        return pomodoroRepository.createSession(session)
    }
}
