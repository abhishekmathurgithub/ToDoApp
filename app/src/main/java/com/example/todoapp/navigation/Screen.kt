package com.example.todoapp.navigation

sealed class Screen(val route: String) {

    object Home : Screen("home")
    object AddTask : Screen("add_task")
}