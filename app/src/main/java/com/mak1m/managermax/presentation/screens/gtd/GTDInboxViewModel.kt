package com.mak1m.managermax.presentation.screens.gtd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Priority
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.usecase.task.CreateTaskUseCase
import com.mak1m.managermax.domain.usecase.task.DeleteTaskUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksByTypeUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GTDInboxUiState(
    val inboxItems: List<Task> = emptyList(),
    val quickAddText: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class GTDInboxViewModel @Inject constructor(
    private val getTasksByTypeUseCase: GetTasksByTypeUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GTDInboxUiState())
    val uiState: StateFlow<GTDInboxUiState> = _uiState.asStateFlow()

    init {
        loadInboxItems()
    }

    private fun loadInboxItems() {
        viewModelScope.launch {
            getTasksByTypeUseCase(TaskType.GTD_INBOX)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { tasks ->
                    _uiState.value = _uiState.value.copy(
                        inboxItems = tasks.filter { it.status != TaskStatus.COMPLETED },
                        isLoading = false
                    )
                }
        }
    }

    fun updateQuickAddText(text: String) {
        _uiState.value = _uiState.value.copy(quickAddText = text)
    }

    fun quickAddToInbox() {
        val text = _uiState.value.quickAddText.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            val task = Task(
                id = 0,
                title = text,
                description = null,
                status = TaskStatus.TODO,
                priority = Priority.NONE,
                dueDate = null,
                categoryId = null,
                type = TaskType.GTD_INBOX,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            createTaskUseCase(task)
            _uiState.value = _uiState.value.copy(quickAddText = "")
        }
    }

    fun processToNextActions(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(type = TaskType.GTD_NEXT_ACTION))
        }
    }

    fun processToProject(task: Task, projectId: Long) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(
                type = TaskType.STANDARD,
                gtdProjectId = projectId
            ))
        }
    }

    fun processToSomeday(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(type = TaskType.GTD_SOMEDAY))
        }
    }

    fun processToReference(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(type = TaskType.GTD_REFERENCE))
        }
    }

    fun deleteItem(task: Task) {
        viewModelScope.launch {
            deleteTaskUseCase(task.id)
        }
    }

    fun markAsDone(task: Task) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(status = TaskStatus.COMPLETED))
        }
    }
}
