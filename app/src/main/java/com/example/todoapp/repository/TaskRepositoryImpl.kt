package com.example.todoapp.repository

import com.example.todoapp.data.TaskDao
import com.example.todoapp.data.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepositoryImpl(
    private val taskDao: TaskDao
) : TaskRepository{
    override suspend fun insertTask(taskEntity: TaskEntity) {
        taskDao.insertTask(taskEntity)
    }

    override fun getAllTask(): Flow<List<TaskEntity>> {
        return taskDao.getALlTask()
    }

    override suspend fun updateTask(taskEntity: TaskEntity) {
        taskDao.updateTask(taskEntity)
    }

    override suspend fun getTaskById(taskId: Int): TaskEntity? {
        return taskDao.getTaskById(taskId)
    }

    override suspend fun deleteTask(taskEntity: TaskEntity) {
        taskDao.deleteTask(taskEntity)
    }

    override fun searchTask(query: String): Flow<List<TaskEntity>> {
        return taskDao.searchTask(query)
    }

    override fun getTaskByPriority(priority: String): Flow<List<TaskEntity>> {
        return taskDao.getTaskByPriority(priority)
    }

    override suspend fun deleteAllTasks() {
        taskDao.deleteAllTasks()
    }
}