package com.example.todoapp.repository

import com.example.todoapp.data.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    suspend fun insertTask(
        taskEntity: TaskEntity
    )

    fun getAllTask(): Flow<List<TaskEntity>>

    suspend fun updateTask(taskEntity: TaskEntity)

    suspend fun getTaskById(taskId: Int): TaskEntity?

    suspend fun deleteTask(taskEntity: TaskEntity)

    fun searchTask(query: String): Flow<List<TaskEntity>>

    fun getTaskByPriority(priority: String): Flow<List<TaskEntity>>

    suspend fun deleteAllTasks()
}