package com.example.todoapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todoapp.navigation.Screen
import com.example.todoapp.ui.screen.home.HomeScreen
import com.example.todoapp.ui.screen.task.AddTaskScreen
import com.example.todoapp.ui.theme.ToDoAppTheme

@ExperimentalAnimationApi
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        //enableEdgeToEdge()
        setContent {
            ToDoAppTheme {
                /*Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }*/

                /*Scaffold() {
                    Box(modifier = Modifier.fillMaxSize()){
                        FloatingActionButton(
                            onClick = {
                                Toast.makeText(navController.context, "Clicked", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                            shape = RectangleShape
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add"
                            )
                        }
                    }

                }*/

                AppNavigation()

            }
        }
    }
}

@Composable
fun AppNavigation(){

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ){

        composable(Screen.Home.route){
            HomeScreen(navController)
        }

        /*composable(Screen.AddTask.route){
            AddTaskScreen(navController)
        }*/

        composable(
            route = "add_task?taskId={taskId}",
            arguments = listOf(
                navArgument("taskId"){
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ){ backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1

            AddTaskScreen(
                navController = navController,
                taskId = taskId
            )
        }
    }
}


