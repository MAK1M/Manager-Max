package com.mak1m.managermax.presentation.screens.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Category
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.usecase.category.GetCategoriesUseCase
import com.mak1m.managermax.domain.usecase.task.DeleteTaskUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksByCategoryUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksByStatusUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TaskFilter {
    ALL, TODO, IN_PROGRESS, COMPLETED
}

enum class TaskSortOrder {
    DUE_DATE, PRIORITY, CREATED_DATE, TITLE
}

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val selectedCategoryId: Long? = null,
    val sortOrder: TaskSortOrder = TaskSortOrder.DUE_DATE,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val getTasksByStatusUseCase: GetTasksByStatusUseCase,
    private val getTasksByCategoryUseCase: GetTasksByCategoryUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    private var tasksJob: Job? = null

    init {
        loadCategories()
        loadTasks()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            getCategoriesUseCase()
                .catch { /* ignore */ }
                .collect { categories ->
                    _uiState.value = _uiState.value.copy(categories = categories)
                }
        }
    }

    private fun loadTasks() {
        // Cancel previous job to avoid race conditions
        tasksJob?.cancel()

        tasksJob = viewModelScope.launch {
            val state = _uiState.value

            val tasksFlow = when {
                state.selectedCategoryId != null -> {
                    getTasksByCategoryUseCase(state.selectedCategoryId)
                }
                state.selectedFilter != TaskFilter.ALL -> {
                    val status = when (state.selectedFilter) {
                        TaskFilter.TODO -> TaskStatus.TODO
                        TaskFilter.IN_PROGRESS -> TaskStatus.IN_PROGRESS
                        TaskFilter.COMPLETED -> TaskStatus.COMPLETED
                        else -> TaskStatus.TODO
                    }
                    getTasksByStatusUseCase(status)
                }
                else -> {
                    getTasksUseCase()
                }
            }

            tasksFlow
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { tasks ->
                    val filteredAndSorted = filterAndSortTasks(tasks)
                    _uiState.value = _uiState.value.copy(
                        tasks = filteredAndSorted,
                        isLoading = false
                    )
                }
        }
    }

    private fun filterAndSortTasks(tasks: List<Task>): List<Task> {
        val state = _uiState.value

        var result = tasks

        // Apply search filter
        if (state.searchQuery.isNotBlank()) {
            result = result.filter { task ->
                task.title.contains(state.searchQuery, ignoreCase = true) ||
                        task.description?.contains(state.searchQuery, ignoreCase = true) == true
            }
        }

        // Apply sorting
        result = when (state.sortOrder) {
            TaskSortOrder.DUE_DATE -> result.sortedBy { it.dueDate ?: Long.MAX_VALUE }
            TaskSortOrder.PRIORITY -> result.sortedByDescending { it.priority.value }
            TaskSortOrder.CREATED_DATE -> result.sortedByDescending { it.createdAt }
            TaskSortOrder.TITLE -> result.sortedBy { it.title.lowercase() }
        }

        return result
    }

    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            selectedCategoryId = null,
            isLoading = true
        )
        loadTasks()
    }

    fun setCategory(categoryId: Long?) {
        _uiState.value = _uiState.value.copy(
            selectedCategoryId = categoryId,
            selectedFilter = TaskFilter.ALL,
            isLoading = true
        )
        loadTasks()
    }

    fun setSortOrder(sortOrder: TaskSortOrder) {
        _uiState.value = _uiState.value.copy(sortOrder = sortOrder)
        // Re-apply sorting without reloading from DB
        _uiState.value = _uiState.value.copy(
            tasks = filterAndSortTasks(_uiState.value.tasks)
        )
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadTasks()
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val newStatus = if (task.status == TaskStatus.COMPLETED) {
                TaskStatus.TODO
            } else {
                TaskStatus.COMPLETED
            }
            updateTaskUseCase(task.copy(status = newStatus))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            deleteTaskUseCase(task.id)
        }
    }
}
