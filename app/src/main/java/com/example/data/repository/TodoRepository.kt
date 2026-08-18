package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.TodoTaskEntity
import com.example.model.TaskPriority
import com.example.model.TodoTaskItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TodoRepository(
    private val database: AppDatabase
) {
    private val todoTaskDao = database.todoTaskDao()

    val allTasks: Flow<List<TodoTaskItem>> = todoTaskDao.getAllTasks().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun initializeDefaultTasksIfNeeded() = withContext(Dispatchers.IO) {
        val count = todoTaskDao.getTaskCount()
        if (count == 0) {
            val defaultTasks = listOf(
                TodoTaskEntity(
                    title = "Finish 45-min Deep Focus Sprint",
                    description = "Work on core project deliverables without phone distractions",
                    priorityName = TaskPriority.URGENT.name,
                    category = "Work",
                    isCompleted = false,
                    estimatedMinutes = 45
                ),
                TodoTaskEntity(
                    title = "Keep Social Media under 30 minutes",
                    description = "Stay within the screen time threshold for all social apps",
                    priorityName = TaskPriority.HIGH.name,
                    category = "Productivity",
                    isCompleted = false,
                    estimatedMinutes = 30
                ),
                TodoTaskEntity(
                    title = "Review Locked & Hidden Apps list",
                    description = "Decide whether to increase threshold or stay focused",
                    priorityName = TaskPriority.MEDIUM.name,
                    category = "Personal",
                    isCompleted = false,
                    estimatedMinutes = 10
                ),
                TodoTaskEntity(
                    title = "Evening 30m Workout or Stretch",
                    description = "Physical wellness break away from all screens",
                    priorityName = TaskPriority.HIGH.name,
                    category = "Health",
                    isCompleted = false,
                    estimatedMinutes = 30
                ),
                TodoTaskEntity(
                    title = "Read 15 pages before bedtime",
                    description = "Wind down without blue light screen exposure",
                    priorityName = TaskPriority.LOW.name,
                    category = "Study",
                    isCompleted = false,
                    estimatedMinutes = 20
                )
            )
            for (task in defaultTasks) {
                todoTaskDao.insertTask(task)
            }
        }
    }

    suspend fun addTask(
        title: String,
        description: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        category: String = "Personal",
        estimatedMinutes: Int = 20
    ): Long = withContext(Dispatchers.IO) {
        val entity = TodoTaskEntity(
            title = title.trim(),
            description = description.trim(),
            priorityName = priority.name,
            category = category.trim(),
            isCompleted = false,
            dueDateMillis = System.currentTimeMillis(),
            createdAtMillis = System.currentTimeMillis(),
            estimatedMinutes = estimatedMinutes
        )
        todoTaskDao.insertTask(entity)
    }

    suspend fun setTaskCompleted(id: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        todoTaskDao.setTaskCompleted(id, completed, completedAt)
    }

    suspend fun deleteTask(id: Long) = withContext(Dispatchers.IO) {
        todoTaskDao.deleteTaskById(id)
    }

    suspend fun clearCompletedTasks() = withContext(Dispatchers.IO) {
        todoTaskDao.clearCompletedTasks()
    }
}
