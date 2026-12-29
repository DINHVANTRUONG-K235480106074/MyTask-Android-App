package com.example.mytask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mytask.ui.screens.HomeScreen
import com.example.mytask.ui.screens.TaskFormScreen
import com.example.mytask.ui.theme.MyTaskTheme
import com.example.mytask.viewmodel.TaskViewModel

private const val ROUTE_HOME = "home"
private const val ARG_TASK_ID = "taskId"
private const val ROUTE_TASK_FORM_PATTERN = "task_form?$ARG_TASK_ID={$ARG_TASK_ID}"
private const val NO_TASK_ID = -1L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb()
            )
        )

        val app = application as MyTaskApplication

        setContent {
            MyTaskTheme {
                MyTaskNavApp(app = app)
            }
        }
    }
}

@Composable
private fun MyTaskNavApp(app: MyTaskApplication) {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModel.provideFactory(app.taskRepository)
    )

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(route = ROUTE_HOME) {
            HomeScreen(
                viewModel = taskViewModel,
                onNavigateToAddTask = {
                    taskViewModel.prepareAddTask()
                    navController.navigate("task_form") {
                        launchSingleTop = true
                    }
                },
                onNavigateToEditTask = { taskId ->
                    taskViewModel.loadTaskForEdit(taskId, forceReload = true)
                    navController.navigate("task_form?$ARG_TASK_ID=$taskId") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = ROUTE_TASK_FORM_PATTERN,
            arguments = listOf(
                navArgument(ARG_TASK_ID) {
                    type = NavType.LongType
                    defaultValue = NO_TASK_ID
                }
            )
        ) { backStackEntry ->
            val rawTaskId = backStackEntry.arguments?.getLong(ARG_TASK_ID) ?: NO_TASK_ID
            val editingTaskId = rawTaskId.takeIf { it > 0L }

            TaskFormScreen(
                taskId = editingTaskId,
                viewModel = taskViewModel,
                onNavigateBack = {
                    navController.popBackStack(route = ROUTE_HOME, inclusive = false)
                }
            )
        }
    }
}
