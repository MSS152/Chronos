package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TodoRepository
import com.example.model.TaskPriority
import com.example.model.TodoTaskItem
import com.example.util.TaskNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter {
    ALL,
    PENDING,
    COMPLETED
}

data class TodoUiState(
    val filter: TaskFilter = TaskFilter.ALL,
    val selectedCategory: String = "All",
    val isAddTaskDialogOpen: Boolean = false,
    val userMessage: String? = null
)

class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDefaultTasksIfNeeded()
        }
    }

    val tasksList: StateFlow<List<TodoTaskItem>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredTasks: StateFlow<List<TodoTaskItem>> = combine(
        tasksList,
        _uiState
    ) { tasks, state ->
        tasks.filter { task ->
            val matchesFilter = when (state.filter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
            }
            val matchesCategory = state.selectedCategory == "All" ||
                    task.category.equals(state.selectedCategory, ignoreCase = true)

            matchesFilter && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(filter = filter)
    }

    fun setCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun openAddTaskDialog() {
        _uiState.value = _uiState.value.copy(isAddTaskDialogOpen = true)
    }

    fun dismissAddTaskDialog() {
        _uiState.value = _uiState.value.copy(isAddTaskDialogOpen = false)
    }

    fun addTask(
        title: String,
        description: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        category: String = "Personal",
        estimatedMinutes: Int = 20
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(
                title = title,
                description = description,
                priority = priority,
                category = category,
                estimatedMinutes = estimatedMinutes
            )
            _uiState.value = _uiState.value.copy(
                isAddTaskDialogOpen = false,
                userMessage = "Task \"$title\" added!"
            )
        }
    }

    fun toggleTaskCompletion(task: TodoTaskItem) {
        viewModelScope.launch {
            val newStatus = !task.isCompleted
            repository.setTaskCompleted(task.id, newStatus)
            if (newStatus) {
                _uiState.value = _uiState.value.copy(
                    userMessage = "Task completed! Great focus."
                )
            }
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
            _uiState.value = _uiState.value.copy(userMessage = "Task removed")
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
            _uiState.value = _uiState.value.copy(userMessage = "Cleared completed tasks")
        }
    }

    fun triggerIncompleteTasksAlert(context: Context) {
        val currentTasks = tasksList.value
        val pendingCount = currentTasks.count { !it.isCompleted }
        if (pendingCount > 0) {
            TaskNotificationManager.sendIncompleteTasksNotification(context, pendingCount)
            _uiState.value = _uiState.value.copy(
                userMessage = "Triggered alert for $pendingCount incomplete tasks with vibration!"
            )
        } else {
            _uiState.value = _uiState.value.copy(
                userMessage = "All tasks are complete! Great job today."
            )
        }
    }

    fun clearUserMessage() {
        _uiState.value = _uiState.value.copy(userMessage = null)
    }

    class Factory(private val repository: TodoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoViewModel(repository) as T
        }
    }
}
