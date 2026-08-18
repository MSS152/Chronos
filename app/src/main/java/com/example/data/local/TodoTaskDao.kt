package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoTaskDao {
    @Query("SELECT * FROM todo_tasks ORDER BY isCompleted ASC, priorityName DESC, createdAtMillis DESC")
    fun getAllTasks(): Flow<List<TodoTaskEntity>>

    @Query("SELECT * FROM todo_tasks WHERE isCompleted = 0 ORDER BY priorityName DESC, createdAtMillis DESC")
    fun getPendingTasks(): Flow<List<TodoTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TodoTaskEntity): Long

    @Update
    suspend fun updateTask(task: TodoTaskEntity)

    @Query("UPDATE todo_tasks SET isCompleted = :isCompleted, completedAtMillis = :completedAt WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, isCompleted: Boolean, completedAt: Long?)

    @Query("DELETE FROM todo_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM todo_tasks WHERE isCompleted = 1")
    suspend fun clearCompletedTasks()

    @Query("SELECT COUNT(*) FROM todo_tasks")
    suspend fun getTaskCount(): Int

    @Query("SELECT COUNT(*) FROM todo_tasks WHERE isCompleted = 0")
    suspend fun getPendingTaskCount(): Int
}
