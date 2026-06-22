package com.mak1m.managermax.domain.usecase.timetracking

import com.mak1m.managermax.domain.model.TimeSession
import com.mak1m.managermax.domain.repository.TimeTrackingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTimeSessionsForTaskUseCase @Inject constructor(
    private val timeTrackingRepository: TimeTrackingRepository
) {
    operator fun invoke(taskId: Long): Flow<List<TimeSession>> {
        return timeTrackingRepository.observeSessionsForTask(taskId)
    }
}
