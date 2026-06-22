package com.mak1m.managermax.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mak1m.managermax.R
import com.mak1m.managermax.presentation.screens.createtask.CreateTaskScreen
import com.mak1m.managermax.presentation.screens.home.HomeScreen
import com.mak1m.managermax.presentation.screens.pomodoro.PomodoroScreen
import com.mak1m.managermax.presentation.screens.settings.SettingsScreen
import com.mak1m.managermax.presentation.screens.taskdetail.TaskDetailScreen
import com.mak1m.managermax.presentation.screens.tasklist.TaskListScreen
import com.mak1m.managermax.presentation.screens.timer.TimerScreen
import com.mak1m.managermax.presentation.screens.gtd.GTDInboxScreen
import com.mak1m.managermax.presentation.screens.gtd.GTDNextActionsScreen

data class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem(
            route = Screen.Home.route,
            titleResId = R.string.nav_home,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        BottomNavItem(
            route = Screen.TaskList.route,
            titleResId = R.string.nav_tasks,
            selectedIcon = Icons.Filled.CheckCircle,
            unselectedIcon = Icons.Outlined.CheckCircle
        ),
        BottomNavItem(
            route = Screen.Pomodoro.route,
            titleResId = R.string.nav_pomodoro,
            selectedIcon = Icons.Filled.Timer,
            unselectedIcon = Icons.Outlined.Timer
        ),
        BottomNavItem(
            route = Screen.GTDInbox.route,
            titleResId = R.string.nav_gtd,
            selectedIcon = Icons.Filled.Inbox,
            unselectedIcon = Icons.Outlined.Inbox
        ),
        BottomNavItem(
            route = Screen.Settings.route,
            titleResId = R.string.nav_settings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings
        )
    )

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }
    val showFab = currentDestination?.route in listOf(
        Screen.Home.route,
        Screen.TaskList.route,
        Screen.GTDInbox.route
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.titleResId)
                                )
                            },
                            label = { Text(stringResource(item.titleResId)) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.CreateTask.route) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.create_task)
                    )
                }
            }
        }
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection),
                bottom = innerPadding.calculateBottomPadding()
            )
        ) {
            // Home
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToTaskList = {
                        navController.navigate(Screen.TaskList.route)
                    },
                    onNavigateToCreateTask = {
                        navController.navigate(Screen.CreateTask.route)
                    },
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate(Screen.TaskDetail.createRoute(taskId))
                    }
                )
            }

            // Task List
            composable(Screen.TaskList.route) {
                TaskListScreen(
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate(Screen.TaskDetail.createRoute(taskId))
                    },
                    onNavigateToCreateTask = {
                        navController.navigate(Screen.CreateTask.route)
                    }
                )
            }

            // Create Task
            composable(Screen.CreateTask.route) {
                CreateTaskScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Task Detail
            composable(
                route = Screen.TaskDetail.route,
                arguments = listOf(
                    navArgument("taskId") { type = NavType.LongType }
                )
            ) {
                TaskDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTimer = { taskId ->
                        navController.navigate(Screen.Timer.createRoute(taskId))
                    }
                )
            }

            // Timer
            composable(
                route = Screen.Timer.route,
                arguments = listOf(
                    navArgument("taskId") { type = NavType.LongType }
                )
            ) {
                TimerScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Pomodoro
            composable(Screen.Pomodoro.route) {
                PomodoroScreen()
            }

            // GTD Inbox
            composable(Screen.GTDInbox.route) {
                GTDInboxScreen(
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate(Screen.TaskDetail.createRoute(taskId))
                    }
                )
            }

            // GTD Next Actions
            composable(Screen.GTDNextActions.route) {
                GTDNextActionsScreen(
                    onNavigateToTaskDetail = { taskId ->
                        navController.navigate(Screen.TaskDetail.createRoute(taskId))
                    }
                )
            }

            // Settings
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}