package com.mak1m.managermax.domain.usecase.category

import com.mak1m.managermax.domain.model.Category
import com.mak1m.managermax.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> {
        return categoryRepository.observeAllCategories()
    }
}
