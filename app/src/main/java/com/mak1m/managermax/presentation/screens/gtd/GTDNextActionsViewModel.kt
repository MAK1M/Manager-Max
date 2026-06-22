package com.mak1m.managermax.presentation.screens.gtd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.model.TaskType
import com.mak1m.managermax.domain.usecase.task.GetTasksByTypeUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GTDNextActionsUiState(
    val nextActions: List<Task> = emptyList(),
    val groupByContext: Boolean = true,
    val contexts: Map<String?, List<Task>> = emptyMap(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class GTDNextActionsViewModel @Inject constructor(
    private val getTasksByTypeUseCase: GetTasksByTypeUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GTDNextActionsUiState())
    val uiState: StateFlow<GTDNextActionsUiState> = _uiState.asStateFlow()

    init {
        loadNextActions()
    }

    private fun loadNextActions() {
        viewModelScope.launch {
            getTasksByTypeUseCase(TaskType.GTD_NEXT_ACTION)
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { tasks ->
                    val activeTasks = tasks.filter { it.status != TaskStatus.COMPLETED }
                    val grouped = activeTasks.groupBy { it.gtdContext }

                    _uiState.value = _uiState.value.copy(
                        nextActions = activeTasks,
                        contexts = grouped,
                        isLoading = false
                    )
                }
        }
    }

    fun toggleGroupByContext() {
        _uiState.value = _uiState.value.copy(
            groupByContext = !_uiState.value.groupByContext
        )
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

    fun updateContext(task: Task, context: String?) {
        viewModelScope.launch {
            updateTaskUseCase(task.copy(gtdContext = context))
        }
    }
}
