package com.mak1m.managermax.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mak1m.managermax.domain.model.Task
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.domain.usecase.task.GetTasksUseCase
import com.mak1m.managermax.domain.usecase.task.GetTasksDueTodayUseCase
import com.mak1m.managermax.domain.usecase.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val todayTasks: List<Task> = emptyList(),
    val upcomingTasks: List<Task> = emptyList(),
    val completedToday: Int = 0,
    val totalToday: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val getTasksDueTodayUseCase: GetTasksDueTodayUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            getTasksDueTodayUseCase()
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
                .collect { tasks ->
                    val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
                    // Sort: incomplete first, then completed
                    val sortedTasks = tasks.sortedBy { it.status == TaskStatus.COMPLETED }
                    _uiState.value = _uiState.value.copy(
                        todayTasks = sortedTasks,
                        completedToday = completedCount,
                        totalToday = tasks.size,
                        isLoading = false
                    )
                }
        }

        viewModelScope.launch {
            val tomorrow = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val nextWeek = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 7)
            }.timeInMillis

            getTasksUseCase()
                .catch { /* ignore */ }
                .collect { tasks ->
                    val upcoming = tasks.filter { task ->
                        task.dueDate?.let { it in tomorrow..nextWeek } == true &&
                                task.status != TaskStatus.COMPLETED
                    }.take(5)
                    _uiState.value = _uiState.value.copy(upcomingTasks = upcoming)
                }
        }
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

    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        loadTasks()
    }
}
