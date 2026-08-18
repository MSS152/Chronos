package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TaskPriority
import com.example.model.TodoTaskItem

@Entity(tableName = "todo_tasks")
data class TodoTaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val priorityName: String = TaskPriority.MEDIUM.name,
    val category: String = "Personal",
    val isCompleted: Boolean = false,
    val dueDateMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null,
    val estimatedMinutes: Int = 20
) {
    fun toDomain(): TodoTaskItem {
        val priority = try {
            TaskPriority.valueOf(priorityName)
        } catch (_: Exception) {
            TaskPriority.MEDIUM
        }
        return TodoTaskItem(
            id = id,
            title = title,
            description = description,
            priority = priority,
            category = category,
            isCompleted = isCompleted,
            dueDateMillis = dueDateMillis,
            createdAtMillis = createdAtMillis,
            completedAtMillis = completedAtMillis,
            estimatedMinutes = estimatedMinutes
        )
    }

    companion object {
        fun fromDomain(domain: TodoTaskItem): TodoTaskEntity {
            return TodoTaskEntity(
                id = domain.id,
                title = domain.title,
                description = domain.description,
                priorityName = domain.priority.name,
                category = domain.category,
                isCompleted = domain.isCompleted,
                dueDateMillis = domain.dueDateMillis,
                createdAtMillis = domain.createdAtMillis,
                completedAtMillis = domain.completedAtMillis,
                estimatedMinutes = domain.estimatedMinutes
            )
        }
    }
}
