package com.example.mytask

import android.app.Application
import com.example.mytask.data.local.TaskDatabase
import com.example.mytask.data.repository.TaskRepository

class MyTaskApplication : Application() {
    val database: TaskDatabase by lazy { TaskDatabase.getInstance(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
}
