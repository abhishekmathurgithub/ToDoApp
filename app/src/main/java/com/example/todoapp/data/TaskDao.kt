package com.example.todoapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(
        taskEntity: TaskEntity
    )

    @Query("SELECT * FROM task_table ORDER BY id DESC")
    fun getALlTask() : Flow<List<TaskEntity>>

    @Update
    suspend fun updateTask(
        taskEntity: TaskEntity
    )

    @Query("SELECT * FROM task_table WHERE id = :taskId")
    suspend fun getTaskById(
        taskId: Int
    ): TaskEntity?

    @Delete
    suspend fun deleteTask(taskEntity: TaskEntity)

    @Query("""
        SELECT * FROM task_table
        WHERE title LIKE '%' || :searchQuery || '%'
    """)
    fun searchTask(searchQuery: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM task_table WHERE priority = :priority")
    fun getTaskByPriority(priority: String): Flow<List<TaskEntity>>

    @Query("DELETE FROM task_table")
    suspend fun deleteAllTasks()
}