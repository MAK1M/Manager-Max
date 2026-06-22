package com.mak1m.managermax.presentation.screens.createtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Category
import com.mak1m.managermax.domain.model.Priority
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.usecase.category.GetCategoriesUseCase
import com.mak1m.managermax.domain.usecase.task.CreateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateTaskUiState(
    val title: String = "",
    val description: String = "",
    val dueDate: Long? = null,
    val dueTime: Pair<Int, Int>? = null, // hour, minute
    val priority: Int = 1,
    val categoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val taskType: TaskType = TaskType.STANDARD,
    val estimatedPomodoros: Int = 1,
    val isRecurring: Boolean = false,
    val recurringPattern: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val titleError: String? = null,
    val error: String? = null
)

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTaskUiState())
    val uiState: StateFlow<CreateTaskUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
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

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            titleError = null
        )
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateDueDate(date: Long?) {
        _uiState.value = _uiState.value.copy(dueDate = date)
    }

    fun updateDueTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(dueTime = Pair(hour, minute))
    }

    fun clearDueTime() {
        _uiState.value = _uiState.value.copy(dueTime = null)
    }

    fun updatePriority(priority: Int) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun updateCategory(categoryId: Long?) {
        _uiState.value = _uiState.value.copy(categoryId = categoryId)
    }

    fun updateTaskType(type: TaskType) {
        _uiState.value = _uiState.value.copy(taskType = type)
    }

    fun updateEstimatedPomodoros(count: Int) {
        _uiState.value = _uiState.value.copy(estimatedPomodoros = count.coerceIn(1, 10))
    }

    fun toggleRecurring() {
        _uiState.value = _uiState.value.copy(
            isRecurring = !_uiState.value.isRecurring
        )
    }

    fun updateRecurringPattern(pattern: String?) {
        _uiState.value = _uiState.value.copy(recurringPattern = pattern)
    }

    fun saveTask() {
        val state = _uiState.value

        // Validate
        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = "Title is required")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, error = null)

            try {
                // Combine date and time
                val combinedDueDate = state.dueDate?.let { date ->
                    state.dueTime?.let { (hour, minute) ->
                        java.util.Calendar.getInstance().apply {
                            timeInMillis = date
                            set(java.util.Calendar.HOUR_OF_DAY, hour)
                            set(java.util.Calendar.MINUTE, minute)
                            set(java.util.Calendar.SECOND, 0)
                            set(java.util.Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    } ?: date
                }

                val task = Task(
                    id = 0,
                    title = state.title.trim(),
                    description = state.description.takeIf { it.isNotBlank() },
                    status = TaskStatus.TODO,
                    priority = Priority.fromValue(state.priority),
                    dueDate = combinedDueDate,
                    categoryId = state.categoryId,
                    type = state.taskType,
                    estimatedPomodoros = if (state.taskType == TaskType.POMODORO) state.estimatedPomodoros else null,
                    isRecurring = state.isRecurring,
                    recurringPattern = state.recurringPattern,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                createTaskUseCase(task)
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = e.message ?: "Failed to save task"
                )
            }
        }
    }
}
