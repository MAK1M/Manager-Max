package com.mak1m.managermax.domain.usecase.timetracking

import com.mak1m.managermax.domain.model.TimeSession
import com.mak1m.managermax.domain.repository.TimeTrackingRepository
import javax.inject.Inject

class CreateTimeSessionUseCase @Inject constructor(
    private val timeTrackingRepository: TimeTrackingRepository
) {
    suspend operator fun invoke(session: TimeSession): Long {
        return timeTrackingRepository.createSession(session)
    }
}
