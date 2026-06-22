package com.mak1m.managermax.domain.model

data class GTDProject(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val status: GTDProjectStatus = GTDProjectStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    val isActive: Boolean
        get() = status == GTDProjectStatus.ACTIVE
}

enum class GTDProjectStatus {
    ACTIVE,
    COMPLETED,
    ON_HOLD,
    CANCELLED
}
