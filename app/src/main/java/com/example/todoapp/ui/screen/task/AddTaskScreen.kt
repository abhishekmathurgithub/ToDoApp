package com.example.todoapp.ui.screen.task

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavController
import com.example.todoapp.components.PriorityItem
import com.example.todoapp.components.UIEvent
import com.example.todoapp.data.TaskEntity
import com.example.todoapp.ui.theme.Purple40
import com.example.todoapp.viewmodel.TaskViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    navController: NavController,
    taskId: Int){

    val view = LocalView.current

    SideEffect {

        val window = (view.context as Activity).window

        window.statusBarColor = Purple40.toArgb()

        WindowCompat
            .getInsetsController(window, view)
            .isAppearanceLightStatusBars = false
    }

    var title by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var selectedPriority by remember {
        mutableStateOf(PriorityItem.LOW)
    }

    var viewModel: TaskViewModel = koinViewModel()

    val context = LocalContext.current

    var task by remember {
        mutableStateOf<TaskEntity?>(null)
    }

    LaunchedEffect(taskId) {

        Log.d("EDIT_TASK", "Task Id = $taskId")

        if (taskId != -1){

            task = viewModel.getTaskById(taskId)

            Log.d("EDIT_TASK", "Task = $task")

            task?.let {

                title = it.title
                description = it.description
                selectedPriority = PriorityItem.valueOf(it.priority)
            }

           /* title = task?.title ?: ""

            description = task?.description ?: ""

            selectedPriority =
                PriorityItem.valueOf(
                    task?.priority ?: "LOW"
                )*/
        }


        viewModel.uiEvent.collect { event ->

            Log.d("AddTaskScreen", "Event Received")

            when (event){

                is UIEvent.ShowToast -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                UIEvent.NavigateBack -> {
                    navController.popBackStack()
                }

                else -> {}
            }
        }
    }


    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Add Task")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Purple40,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            //Save Task

                            if (taskId == -1){
                                viewModel.addTask(
                                    title = title,
                                    description = description,
                                    priority = selectedPriority.name
                                )
                            }else{
                                viewModel.updateTask(
                                    TaskEntity(
                                        id = taskId,
                                        title = title,
                                        description = description,
                                        priority = selectedPriority.name
                                    )
                                )
                            }




                            //navController.popBackStack()
                        }
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(

                value = title,
                onValueChange = {
                    title = it
                },
                label = {
                    Text("Title")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = !expanded
                }
            ) {
                OutlinedTextField(
                    value = selectedPriority.name,
                    onValueChange = {},
                    readOnly = true,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    color = getPriorityColor(selectedPriority),
                                    shape = CircleShape
                                )
                        )
                    },
                    label = {
                        Text("Priority")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    PriorityItem.entries.forEach { priority ->
                        DropdownMenuItem(
                            text = {
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(
                                                color = getPriorityColor(priority),
                                                shape = CircleShape
                                            )
                                    )

                                    Spacer(
                                        modifier = Modifier.width(8.dp)
                                    )

                                    Text(priority.name)
                                }
                            },
                            onClick = {
                                selectedPriority = priority
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                },
                label = {
                    Text("Description")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            )
        }
    }


}

fun getPriorityColor(priorityItem: PriorityItem) : Color{

    return when(priorityItem){

        PriorityItem.LOW -> Color.Green
        PriorityItem.MEDIUM -> Color.Yellow
        PriorityItem.HIGH -> Color.Red
    }
}