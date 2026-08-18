package com.example.todoapp.ui.screen.home

import android.R
import android.annotation.SuppressLint
import android.text.Layout
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.todoapp.components.TaskFilter
import com.example.todoapp.components.UIEvent
import com.example.todoapp.navigation.Screen
import com.example.todoapp.ui.screen.task.TaskCard
import com.example.todoapp.ui.screen.toolbar.MoreMenu
import com.example.todoapp.ui.screen.toolbar.StatusBarColor
import com.example.todoapp.ui.theme.Purple40
import com.example.todoapp.viewmodel.TaskViewModel
import org.koin.androidx.compose.koinViewModel

@SuppressLint("RememberReturnType")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: TaskViewModel = koinViewModel()
){

    StatusBarColor(Purple40)

    val tasks by viewModel.tasks.collectAsState()
    val snackBarHostState = remember{
        SnackbarHostState()
    }

    var isSearching by remember {
        mutableStateOf(false)
    }

    val searchQuery by viewModel
        .searchQuery
        .collectAsState()

    var filterExpanded by remember {
        mutableStateOf(false)
    }

    var showDeleteAllDialog by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {

        viewModel.uiEvent.collect { event ->

            when (event){

               is UIEvent.ShowDeleteSnackbar -> {

                   val result = snackBarHostState.showSnackbar(
                       message = "Task Deleted",
                       actionLabel = "UNDO"
                   )

                   if (result == SnackbarResult.ActionPerformed){
                       viewModel.restoreTask(event.taskEntity)
                   }
               }

                UIEvent.ShowDeleteAllSnackbar -> {
                    snackBarHostState.showSnackbar(
                        message = "All Task Deleted"
                    )
                }

                is UIEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {

                }
            }
        }
    }

    if (showDeleteAllDialog){

        AlertDialog(

            onDismissRequest = {

                showDeleteAllDialog = false
            },

            title = {
                Text("Delete All Tasks")
            },

            text = {
                Text("Are you sure you want to delete all tasks?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllTasks()
                        showDeleteAllDialog = false
                    }
                ) {
                    Text("OK")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteAllDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(

        topBar = {
            TopAppBar(

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple40,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),

                title = {

                    if (isSearching){
                        TextField(
                            value = searchQuery,

                            onValueChange = {
                                viewModel.onSearchQueryChanged(it)
                            },

                            placeholder = {
                                Text("Search Task")
                            },

                            singleLine = true,

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(12.dp),

                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,

                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,

                                cursorColor = Purple40
                            )
                        )
                    }else{
                        Text(
                            text = "ToDo",
                            fontSize = 18.sp
                        )
                    }

                },

                navigationIcon = {
                    if (isSearching){
                        IconButton(
                            onClick = {
                                isSearching = false
                                viewModel.onSearchQueryChanged("")
                            }
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = null
                            )
                        }
                    }
                },

                actions = {

                    if (!isSearching){
                        IconButton(
                            onClick = {
                                isSearching = true
                            }
                        ) { Icon(
                            Icons.Default.Search,
                            contentDescription = null
                        )
                        }

                        IconButton(
                            onClick = {
                                // Filter
                                filterExpanded = true
                            }
                        ) {

                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filter"
                            )
                        }

                        DropdownMenu(
                            expanded = filterExpanded,

                            onDismissRequest = {
                                filterExpanded = false
                            }
                        ) {

                            DropdownMenuItem(

                                text = {
                                    Text("All")
                                },
                                onClick = {
                                    viewModel.setFilter(
                                        TaskFilter.ALL
                                    )

                                    filterExpanded = false
                                }
                            )

                            DropdownMenuItem(

                                text = {
                                    Text("LOW")
                                },
                                onClick = {
                                    viewModel.setFilter(
                                        TaskFilter.LOW
                                    )

                                    filterExpanded = false
                                }
                            )

                            DropdownMenuItem(

                                text = {
                                    Text("Medium Priority")
                                },

                                onClick = {

                                    viewModel.setFilter(
                                        TaskFilter.MEDIUM
                                    )

                                    filterExpanded = false
                                }
                            )

                            DropdownMenuItem(

                                text = {
                                    Text("High Priority")
                                },

                                onClick = {

                                    viewModel.setFilter(
                                        TaskFilter.HIGH
                                    )

                                    filterExpanded = false
                                }
                            )


                        }

                        MoreMenu(

                            onDeleteAllClick = {
                                showDeleteAllDialog = true
                            }
                        )
                    }
                }
            )
        },

        snackbarHost = {
            SnackbarHost(snackBarHostState)
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("add_task?taskId=-1")
                },
                shape = RectangleShape
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Task"
                )
            }
        }
    ) { padding ->

        if (tasks.isEmpty()){

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = "No Data Found"
                )
            }
        }else{
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(
                    items = tasks,
                    key = { task -> task.id}
                ){ task ->

                    Log.d("TASK_LIST", "Task Id = ${task.id}")

                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            if (dismissValue == SwipeToDismissBoxValue.EndToStart){
                                viewModel.deleteTask(task)

                                true
                            }else{
                                false
                            }
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,

                        backgroundContent = {

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ){
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                )
                            }
                        },
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true
                    ){

                        TaskCard(
                            task = task,
                            onClick = {
                                Log.d("task_id", task.id.toString())
                                navController.navigate("add_task?taskId=${task.id}")
                            }
                        )
                    }


                }
            }
        }
    }
}