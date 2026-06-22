package com.mak1m.managermax.domain.usecase.pomodoro

import com.mak1m.managermax.domain.model.PomodoroSession
import com.mak1m.managermax.domain.repository.PomodoroRepository
import javax.inject.Inject

class UpdatePomodoroSessionUseCase @Inject constructor(
    private val pomodoroRepository: PomodoroRepository
) {
    suspend operator fun invoke(session: PomodoroSession) {
        pomodoroRepository.updateSession(session)
    }
}
