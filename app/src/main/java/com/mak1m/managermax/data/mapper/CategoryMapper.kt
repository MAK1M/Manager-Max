package com.mak1m.managermax.data.mapper

import com.mak1m.managermax.data.local.entity.CategoryEntity
import com.mak1m.managermax.domain.model.Category
import javax.inject.Inject

class CategoryMapper @Inject constructor() {

    fun toDomain(entity: CategoryEntity): Category {
        return Category(
            id = entity.id,
            name = entity.name,
            colorHex = entity.colorHex,
            iconName = entity.iconName,
            isCustom = entity.isCustom,
            sortOrder = entity.sortOrder,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: Category): CategoryEntity {
        return CategoryEntity(
            id = domain.id,
            name = domain.name,
            colorHex = domain.colorHex,
            iconName = domain.iconName,
            isCustom = domain.isCustom,
            sortOrder = domain.sortOrder,
            createdAt = domain.createdAt
        )
    }

    fun toDomainList(entities: List<CategoryEntity>): List<Category> {
        return entities.map { toDomain(it) }
    }
}
