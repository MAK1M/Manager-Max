package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.CategoryDao
import com.mak1m.managermax.data.mapper.CategoryMapper
import com.mak1m.managermax.domain.model.Category
import com.mak1m.managermax.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val categoryMapper: CategoryMapper
) : CategoryRepository {

    override fun observeAllCategories(): Flow<List<Category>> {
        return categoryDao.observeAllCategories().map { categoryMapper.toDomainList(it) }
    }

    override fun observeCustomCategories(): Flow<List<Category>> {
        return categoryDao.observeCustomCategories().map { categoryMapper.toDomainList(it) }
    }

    override fun observeCategoryById(id: Long): Flow<Category?> {
        return categoryDao.observeCategoryById(id).map { it?.let { categoryMapper.toDomain(it) } }
    }

    override suspend fun getAllCategories(): List<Category> {
        return categoryMapper.toDomainList(categoryDao.getAllCategories())
    }

    override suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.let { categoryMapper.toDomain(it) }
    }

    override suspend fun getCategoryByName(name: String): Category? {
        return categoryDao.getCategoryByName(name)?.let { categoryMapper.toDomain(it) }
    }

    override suspend fun createCategory(category: Category): Long {
        val maxSortOrder = categoryDao.getMaxSortOrder() ?: -1
        val entity = categoryMapper.toEntity(category.copy(sortOrder = maxSortOrder + 1))
        return categoryDao.insertCategory(entity)
    }

    override suspend fun updateCategory(category: Category) {
        val entity = categoryMapper.toEntity(category)
        categoryDao.updateCategory(entity)
    }

    override suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteCategoryById(categoryId)
    }

    override suspend fun updateSortOrder(categoryId: Long, sortOrder: Int) {
        categoryDao.updateSortOrder(categoryId, sortOrder)
    }
}
