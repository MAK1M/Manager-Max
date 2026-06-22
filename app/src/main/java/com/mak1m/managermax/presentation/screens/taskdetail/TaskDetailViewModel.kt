package com.mak1m.managermax.presentation.screens.taskdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Category
import com.mak1m.managermax.domain.model.Priority
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TimeSession
import com.mak1m.managermax.domain.usecase.category.GetCategoriesUseCase
import com.mak1m.managermax.domain.usecase.task.DeleteTaskUseCase
import com.mak1m.managermax.domain.usecase.task.GetTaskByIdUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import com.mak1m.managermax.domain.usecase.timetracking.GetTimeSessionsForTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskDetailUiState(
    val task: Task? = null,
    val category: Category? = null,
    val categories: List<Category> = emptyList(),
    val timeSessions: List<TimeSession> = emptyList(),
    val totalTimeTracked: Long = 0,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTaskByIdUseCase: GetTaskByIdUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getTimeSessionsForTaskUseCase: GetTimeSessionsForTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val taskId: Long = checkNotNull(savedStateHandle["taskId"])

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        loadTask()
        loadCategories()
        loadTimeSessions()
    }

    private fun loadTask() {
        viewModelScope.launch {
            getTaskByIdUseCase(taskId)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { task ->
                    _uiState.value = _uiState.value.copy(
                        task = task,
                        isLoading = false
                    )
                    // Load category if task has one
                    task?.categoryId?.let { loadCategoryForTask(it) }
                }
        }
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

    private fun loadCategoryForTask(categoryId: Long) {
        val category = _uiState.value.categories.find { it.id == categoryId }
        _uiState.value = _uiState.value.copy(category = category)
    }

    private fun loadTimeSessions() {
        viewModelScope.launch {
            getTimeSessionsForTaskUseCase(taskId)
                .catch { /* ignore */ }
                .collect { sessions ->
                    val totalTime = sessions.sumOf { it.duration }
                    _uiState.value = _uiState.value.copy(
                        timeSessions = sessions,
                        totalTimeTracked = totalTime
                    )
                }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(updatedAt = System.currentTimeMillis()))
            // Update local state immediately for responsive UI
            _uiState.value = _uiState.value.copy(task = task.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleTaskCompletion() {
        val task = _uiState.value.task ?: return
        val newStatus = if (task.status == TaskStatus.COMPLETED) {
            TaskStatus.TODO
        } else {
            TaskStatus.COMPLETED
        }
        updateTask(task.copy(status = newStatus))
    }

    fun updateStatus(status: TaskStatus) {
        val task = _uiState.value.task ?: return
        updateTask(task.copy(status = status))
    }

    fun updatePriority(priority: Priority) {
        val task = _uiState.value.task ?: return
        updateTask(task.copy(priority = priority))
    }

    fun updateCategory(categoryId: Long?) {
        val task = _uiState.value.task ?: return
        updateTask(task.copy(categoryId = categoryId))
        // Update UI state with new category
        val newCategory = if (categoryId != null) {
            _uiState.value.categories.find { it.id == categoryId }
        } else {
            null
        }
        _uiState.value = _uiState.value.copy(category = newCategory)
    }

    fun updateDueDate(dueDate: Long?) {
        val task = _uiState.value.task ?: return
        updateTask(task.copy(dueDate = dueDate))
    }

    fun updateNotes(notes: String) {
        val task = _uiState.value.task ?: return
        updateTask(task.copy(description = notes))
    }

    fun deleteTask() {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
            _uiState.value = _uiState.value.copy(isDeleted = true)
        }
    }
}
