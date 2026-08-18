package com.example.todoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.components.TaskFilter
import com.example.todoapp.components.UIEvent
import com.example.todoapp.data.TaskEntity
import com.example.todoapp.repository.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.PairSerializer

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel(){

    private val _uiEvent = MutableSharedFlow<UIEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(TaskFilter.ALL)
    val selectedFilter = _selectedFilter.asStateFlow()

    /*val tasks = repository
        .getAllTask()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )*/

   /* val tasks = searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()){
                repository.getAllTask()
            }else{
                repository.searchTask(query)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )*/

    val tasks = combine(
        searchQuery,
        selectedFilter
    ){query, filter ->

        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        when{

            query.isNotBlank() -> {
                repository.searchTask(query)
            }

            filter == TaskFilter.ALL -> {
                repository.getAllTask()
            }

            else -> {
                repository.getTaskByPriority(
                    filter.name
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun addTask(
        title: String,
        description: String,
        priority: String
    ){

        viewModelScope.launch {

            if (title.isBlank()){
                _uiEvent.emit(
                    UIEvent.ShowToast("title can not be emty")
                )
                return@launch
            }

            if (priority.isBlank()){
                _uiEvent.emit(
                    UIEvent.ShowToast("priority can not be emty")
                )
                return@launch
            }

            if (description.isBlank()){
                _uiEvent.emit(
                    UIEvent.ShowToast("description can not be emty")
                )
                return@launch
            }

            try {
                repository.insertTask(
                    TaskEntity(
                        title = title,
                        description = description,
                        priority = priority
                    )
                )

                _uiEvent.emit(
                    UIEvent.ShowToast(
                        "Task Saved Successfully"
                    )
                )
                Log.d("RoomDB", "Task inserted")

                _uiEvent.emit(
                    UIEvent.NavigateBack
                )
            }catch (ex: Exception){
                _uiEvent.emit(
                    UIEvent.ShowToast("Failed to save task")
                )
            }
        }
    }

    suspend fun getTaskById(
        taskId: Int
    ): TaskEntity?{
        return repository.getTaskById(taskId)
    }

    fun updateTask(taskEntity: TaskEntity){

        viewModelScope.launch {

            repository.updateTask(taskEntity)
            _uiEvent.emit(
                UIEvent.ShowToast(
                    "Task updated successfully"
                )
            )
            _uiEvent.emit(
                UIEvent.NavigateBack
            )
        }
    }

    fun deleteTask(taskEntity: TaskEntity){

        viewModelScope.launch {

            repository.deleteTask(taskEntity)

            /*_uiEvent.emit(
                UIEvent.ShowToast(
                    "Task Delted Successfully"
                )
            )
*/
            _uiEvent.emit(
                UIEvent.ShowDeleteSnackbar(taskEntity)
            )
        }
    }

    fun restoreTask(taskEntity: TaskEntity){

        viewModelScope.launch {
            repository.insertTask(taskEntity)
        }
    }

    fun onSearchQueryChanged(query: String){
        _searchQuery.value = query
    }

    fun setFilter(filter: TaskFilter){
        _selectedFilter.value = filter
    }

    fun deleteAllTasks(){

        viewModelScope.launch {

            repository.deleteAllTasks()

            _uiEvent.emit(UIEvent.ShowDeleteAllSnackbar)
        }
    }
}