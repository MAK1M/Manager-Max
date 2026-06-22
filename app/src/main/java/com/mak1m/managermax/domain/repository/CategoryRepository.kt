package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    fun observeAllCategories(): Flow<List<Category>>

    fun observeCustomCategories(): Flow<List<Category>>

    fun observeCategoryById(id: Long): Flow<Category?>

    suspend fun getAllCategories(): List<Category>

    suspend fun getCategoryById(id: Long): Category?

    suspend fun getCategoryByName(name: String): Category?

    suspend fun createCategory(category: Category): Long

    suspend fun updateCategory(category: Category)

    suspend fun deleteCategory(categoryId: Long)

    suspend fun updateSortOrder(categoryId: Long, sortOrder: Int)
}
