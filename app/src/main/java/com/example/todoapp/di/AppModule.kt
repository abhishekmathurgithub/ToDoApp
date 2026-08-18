package com.example.todoapp.di

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.todoapp.data.TaskDatabase
import com.example.todoapp.repository.TaskRepository
import com.example.todoapp.repository.TaskRepositoryImpl
import com.example.todoapp.viewmodel.TaskViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {

        Room.databaseBuilder(
            get(),
            TaskDatabase::class.java,
            "task_database"
        ).build()
    }

    single {
        get<TaskDatabase>().taskDao()
    }

    single<TaskRepository> {
        TaskRepositoryImpl(get())
    }

    viewModel {
        TaskViewModel(get())
    }
}