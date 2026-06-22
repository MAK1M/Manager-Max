package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.GTDProjectEntity
import com.mak1m.managermax.domain.model.GTDProject
import com.mak1m.managermax.domain.model.GTDProjectStatus
import javax.inject.Inject

class GTDProjectMapper @Inject constructor() {

    fun toDomain(entity: GTDProjectEntity): GTDProject {
        return GTDProject(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            status = GTDProjectStatus.valueOf(entity.status),
            createdAt = entity.createdAt,
            completedAt = entity.completedAt
        )
    }

    fun toEntity(domain: GTDProject): GTDProjectEntity {
        return GTDProjectEntity(
            id = domain.id,
            name = domain.name,
            description = domain.description,
            status = domain.status.name,
            createdAt = domain.createdAt,
            completedAt = domain.completedAt
        )
    }

    fun toDomainList(entities: List<GTDProjectEntity>): List<GTDProject> {
        return entities.map { toDomain(it) }
    }
}
