package com.example.mytask.data.repository

import com.example.mytask.data.local.TaskDao
import com.example.mytask.data.local.TaskEntity
import com.example.mytask.data.local.TaskPriority
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun observeAllTasks(): Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    suspend fun getTaskById(id: Long): TaskEntity? = taskDao.getTaskById(id)

    suspend fun insertTask(
        title: String,
        description: String,
        dueDate: Long?,
        priority: TaskPriority,
        createdAt: Long = System.currentTimeMillis()
    ): Long {
        val entity = TaskEntity(
            title = title,
            description = description,
            dueDate = dueDate,
            priority = priority.code,
            isCompleted = false,
            createdAt = createdAt
        )
        return taskDao.insertTask(entity)
    }

    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskEntity): Int = taskDao.updateTask(task)

    suspend fun updateTaskContent(
        id: Long,
        title: String,
        description: String,
        dueDate: Long?,
        priority: TaskPriority
    ): Int {
        return taskDao.updateTaskContent(
            id = id,
            title = title,
            description = description,
            dueDate = dueDate,
            priority = priority.code
        )
    }

    suspend fun updateTaskCompletion(id: Long, isCompleted: Boolean): Int {
        return taskDao.updateTaskCompletion(id = id, isCompleted = isCompleted)
    }

    suspend fun deleteTask(task: TaskEntity): Int = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Long): Int = taskDao.deleteTaskById(id)
}
