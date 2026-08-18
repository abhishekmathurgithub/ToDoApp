package com.example.todoapp.components

import com.example.todoapp.data.TaskEntity

sealed class UIEvent {

    data class ShowToast(
        val message: String
    ): UIEvent()

    data class ShowDeleteSnackbar(
        val taskEntity: TaskEntity
    ): UIEvent()

    object ShowDeleteAllSnackbar: UIEvent()

    object NavigateBack : UIEvent()
}